import { ImageOff } from 'lucide-react'
import { useEffect, useState } from 'react'
import { imageUrl } from '../api/client'

interface ItemImageProps {
  path?: string | null
  alt: string
  className?: string
  fit?: 'cover' | 'contain'
}

export function ItemImage({ path, alt, className = 'h-40 w-full', fit = 'cover' }: ItemImageProps) {
  const [failed, setFailed] = useState(false)
  const url = imageUrl(path)

  useEffect(() => setFailed(false), [path])

  if (!url || failed) {
    return (
      <div className={`${className} flex flex-col items-center justify-center gap-1 rounded-lg bg-slate-100 text-slate-400`}>
        <ImageOff size={24} />
        <span className="text-xs">No photo</span>
      </div>
    )
  }

  return (
    <img
      src={url}
      alt={alt}
      className={`${className} rounded-lg ${fit === 'contain' ? 'object-contain' : 'object-cover'}`}
      onError={() => setFailed(true)}
    />
  )
}
