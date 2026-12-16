import { Camera, ImagePlus, X } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import { ACCEPTED_IMAGE_TYPES, MAX_IMAGE_BYTES } from '../api/client'

interface PhotoPickerProps {
  file: File | null
  onFileChange: (file: File | null) => void
  error?: string
  disabled?: boolean
}

const ACCEPT = ACCEPTED_IMAGE_TYPES.join(',')

export function PhotoPicker({ file, onFileChange, error, disabled }: PhotoPickerProps) {
  const cameraInput = useRef<HTMLInputElement>(null)
  const libraryInput = useRef<HTMLInputElement>(null)
  const [previewUrl, setPreviewUrl] = useState<string | null>(null)
  const [localError, setLocalError] = useState('')

  useEffect(() => {
    if (!file) {
      setPreviewUrl(null)
      return
    }
    const url = URL.createObjectURL(file)
    setPreviewUrl(url)
    return () => URL.revokeObjectURL(url)
  }, [file])

  const selectFile = (selected: File | null) => {
    if (!selected) return
    setLocalError('')
    if (!ACCEPTED_IMAGE_TYPES.includes(selected.type)) {
      setLocalError('Only JPG, JPEG, PNG and WEBP images are allowed.')
      return
    }
    if (selected.size > MAX_IMAGE_BYTES) {
      setLocalError('Image must be smaller than 5 MB.')
      return
    }
    onFileChange(selected)
  }

  const message = localError || error

  return (
    <div className="sm:col-span-2">
      <span className="label">Item photo (optional)</span>
      <div className="flex flex-wrap items-start gap-4 rounded-lg border border-slate-200 bg-slate-50 p-3">
        <div className="flex h-32 w-32 shrink-0 items-center justify-center overflow-hidden rounded-lg border border-dashed border-slate-300 bg-white">
          {previewUrl ? (
            <img src={previewUrl} alt="Selected item preview" className="h-full w-full object-cover" />
          ) : (
            <ImagePlus size={28} className="text-slate-300" />
          )}
        </div>

        <div className="min-w-48 flex-1 space-y-2">
          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              className="button-secondary px-3 py-2 text-xs"
              disabled={disabled}
              onClick={() => cameraInput.current?.click()}
            >
              <Camera size={15} /> Take photo
            </button>
            <button
              type="button"
              className="button-secondary px-3 py-2 text-xs"
              disabled={disabled}
              onClick={() => libraryInput.current?.click()}
            >
              <ImagePlus size={15} /> Upload from gallery
            </button>
            {file && (
              <>
                <button
                  type="button"
                  className="button-secondary px-3 py-2 text-xs"
                  disabled={disabled}
                  onClick={() => libraryInput.current?.click()}
                >
                  Replace
                </button>
                <button
                  type="button"
                  className="button-secondary px-3 py-2 text-xs text-rose-600"
                  disabled={disabled}
                  onClick={() => {
                    setLocalError('')
                    onFileChange(null)
                  }}
                >
                  <X size={15} /> Remove
                </button>
              </>
            )}
          </div>
          <p className="text-xs text-slate-500">
            Use your camera or choose an existing photo from your gallery/computer. JPG, PNG or WEBP up to 5 MB.
          </p>
          {file && <p className="text-xs font-medium text-emerald-700">Selected: {file.name}</p>}
          {message && <p className="text-xs text-rose-600">{message}</p>}
        </div>

        <input
          ref={cameraInput}
          type="file"
          accept={ACCEPT}
          capture="environment"
          className="hidden"
          onChange={(event) => {
            selectFile(event.target.files?.[0] ?? null)
            event.target.value = ''
          }}
        />
        <input
          ref={libraryInput}
          type="file"
          accept={ACCEPT}
          className="hidden"
          onChange={(event) => {
            selectFile(event.target.files?.[0] ?? null)
            event.target.value = ''
          }}
        />
      </div>
    </div>
  )
}
