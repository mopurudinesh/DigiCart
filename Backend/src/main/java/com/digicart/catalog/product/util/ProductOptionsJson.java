package com.digicart.catalog.product.util;

import java.util.LinkedHashMap;
import java.util.Map;

/** Encodes and decodes the small string-to-string option objects stored with product variants. */
public final class ProductOptionsJson {
    private ProductOptionsJson() { }

    public static String write(Map<String,String> values) {
        StringBuilder json=new StringBuilder("{"); boolean first=true;
        for(var entry:values.entrySet()) {
            if(!first) json.append(','); first=false;
            json.append('"').append(escape(entry.getKey())).append("\":\"").append(escape(entry.getValue())).append('"');
        }
        return json.append('}').toString();
    }

    public static Map<String,String> read(String json) {
        if(json==null) return Map.of();
        Parser parser=new Parser(json); return parser.readObject();
    }

    private static String escape(String value) {
        StringBuilder output=new StringBuilder();
        for(int i=0;i<value.length();i++) {
            char c=value.charAt(i);
            switch(c) {
                case '"' -> output.append("\\\"");
                case '\\' -> output.append("\\\\");
                case '\b' -> output.append("\\b");
                case '\f' -> output.append("\\f");
                case '\n' -> output.append("\\n");
                case '\r' -> output.append("\\r");
                case '\t' -> output.append("\\t");
                default -> { if(c<0x20) output.append(String.format("\\u%04x",(int)c)); else output.append(c); }
            }
        }
        return output.toString();
    }

    private static final class Parser {
        private final String input; private int at;
        private Parser(String input){this.input=input;}
        private Map<String,String> readObject() {
            LinkedHashMap<String,String> values=new LinkedHashMap<>(); whitespace(); expect('{'); whitespace();
            if(take('}')) return Map.copyOf(values);
            do { whitespace(); String key=readString(); whitespace(); expect(':'); whitespace(); String value=readString(); values.put(key,value); whitespace(); }
            while(take(','));
            expect('}'); whitespace(); if(at!=input.length()) throw new IllegalArgumentException("Unexpected data after product option JSON");
            return Map.copyOf(values);
        }
        private String readString() {
            expect('"'); StringBuilder value=new StringBuilder();
            while(at<input.length()) {
                char c=input.charAt(at++); if(c=='"') return value.toString();
                if(c!='\\') { if(c<0x20) fail(); value.append(c); continue; }
                if(at>=input.length()) fail(); char escaped=input.charAt(at++);
                switch(escaped) {
                    case '"','\\','/' -> value.append(escaped);
                    case 'b' -> value.append('\b'); case 'f' -> value.append('\f'); case 'n' -> value.append('\n');
                    case 'r' -> value.append('\r'); case 't' -> value.append('\t');
                    case 'u' -> { if(at+4>input.length()) fail(); try { value.append((char)Integer.parseInt(input.substring(at,at+4),16)); } catch(NumberFormatException ex){fail();} at+=4; }
                    default -> fail();
                }
            }
            fail(); return "";
        }
        private void whitespace(){while(at<input.length()&&Character.isWhitespace(input.charAt(at)))at++;}
        private void expect(char wanted){if(at>=input.length()||input.charAt(at++)!=wanted)fail();}
        private boolean take(char wanted){if(at<input.length()&&input.charAt(at)==wanted){at++;return true;}return false;}
        private void fail(){throw new IllegalArgumentException("Invalid product option JSON");}
    }
}
