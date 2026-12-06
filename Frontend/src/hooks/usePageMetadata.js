import { useEffect } from 'react'

export function usePageMetadata(title, description, { noIndex = false } = {}) {
  useEffect(() => {
    document.title = title
    const setMeta = (name, content) => {
      let node = document.querySelector(`meta[name="${name}"]`)
      if (!node) { node = document.createElement('meta'); node.name = name; document.head.appendChild(node) }
      node.content = content
    }
    setMeta('description', description)
    setMeta('robots', noIndex ? 'noindex, nofollow' : 'index, follow')
  }, [title, description, noIndex])
}
