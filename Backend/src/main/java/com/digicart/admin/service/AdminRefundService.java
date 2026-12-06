package com.digicart.admin.service;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.digicart.admin.dto.AdminDtos.RefundAdminView;
import com.digicart.admin.model.AdminAuditEvent;
import com.digicart.admin.model.AdminRefund;
import com.digicart.admin.repository.AdminAuditEventRepository;
import com.digicart.admin.repository.AdminRefundRepository;
import com.digicart.auth.model.UserAccount;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.payment.model.PurchaseOrder;
import com.digicart.payment.repository.PurchaseOrderRepository;
import com.digicart.payment.service.RazorpayGateway;

@Service
public class AdminRefundService {
    private final AdminRefundRepository refunds;
    private final PurchaseOrderRepository orders;
    private final UserAccountRepository users;
    private final AdminAuditEventRepository audit;
    private final RazorpayGateway gateway;
    private final TransactionTemplate transactions;

    public AdminRefundService(AdminRefundRepository refunds, PurchaseOrderRepository orders, UserAccountRepository users,
            AdminAuditEventRepository audit, RazorpayGateway gateway,
            org.springframework.transaction.PlatformTransactionManager transactionManager) {
        this.refunds=refunds;this.orders=orders;this.users=users;this.audit=audit;this.gateway=gateway;
        this.transactions=new TransactionTemplate(transactionManager);
    }

    public RefundAdminView requestFullRefund(long orderId, AuthenticatedUser principal) {
        AdminRefund refund=transactions.execute(status -> {
            PurchaseOrder order=orders.findByIdForUpdate(orderId).orElseThrow(() -> new AdminProblem(HttpStatus.NOT_FOUND,"ORDER_NOT_FOUND","Order not found."));
            AdminRefund existing=refunds.findForUpdateByOrderId(orderId).orElse(null);
            if(existing!=null) {
                if("PROCESSED".equals(existing.getStatus())||"PENDING".equals(existing.getStatus())) return existing;
                order.updateRefundStatus("RECONCILIATION_REQUIRED");
                return existing;
            }
            if(!"SUCCESS".equals(order.getStatus())) throw new AdminProblem(HttpStatus.CONFLICT,"ORDER_NOT_PAID","Only a paid order can be refunded.");
            if(order.getRazorpayPaymentId()==null) throw new AdminProblem(HttpStatus.CONFLICT,"PAYMENT_REFERENCE_MISSING","This order has no confirmed provider payment reference.");
            if(order.getTotalAmount().compareTo(new java.math.BigDecimal("1.00"))<0) throw new AdminProblem(HttpStatus.CONFLICT,"REFUND_AMOUNT_TOO_SMALL","Razorpay requires a refund of at least ₹1.00.");
            UserAccount actor=users.findById(principal.id()).orElseThrow(() -> new AdminProblem(HttpStatus.UNAUTHORIZED,"ADMIN_ACCOUNT_NOT_FOUND","Administrator account is no longer available."));
            AdminRefund saved=refunds.saveAndFlush(new AdminRefund(order,actor,UUID.randomUUID().toString(),order.getRazorpayPaymentId(),order.getTotalAmount()));
            order.updateRefundStatus("REQUESTED");
            audit.save(new AdminAuditEvent(actor,"ORDER",orderId,"REQUEST_FULL_REFUND","{\"amount\":"+order.getTotalAmount()+"}"));
            return saved;
        });

        if("PROCESSED".equals(refund.getStatus())||"PENDING".equals(refund.getStatus())) return toView(refund);
        try {
            long paise=refund.getAmount().movePointRight(2).longValueExact();
            RazorpayGateway.ProviderRefund response=gateway.refundPayment(refund.getProviderPaymentId(),paise,refund.getIdempotencyKey());
            AdminRefund current=refunds.findByOrder_Id(orderId).orElseThrow();
            current.updateProviderResult(response.id(),response.status());
            PurchaseOrder order=orders.findById(orderId).orElseThrow();
            order.updateRefundStatus(current.getStatus());
            return toView(current);
        } catch(RuntimeException exception) {
            AdminRefund current=refunds.findByOrder_Id(orderId).orElseThrow();
            current.markUncertain();
            orders.findById(orderId).ifPresent(order->order.updateRefundStatus("RECONCILIATION_REQUIRED"));
            return toView(current);
        }
    }

    private static RefundAdminView toView(AdminRefund refund) {
        return new RefundAdminView(refund.getOrder().getId(),refund.getStatus(),refund.getProviderRefundId(),
                refund.getAmount(),refund.getResultMessage(),refund.getUpdatedAt());
    }
}
