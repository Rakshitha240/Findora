import { zodResolver } from '@hookform/resolvers/zod'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { useNavigate } from 'react-router-dom'
import { z } from 'zod'
import { api, errorMessage, uploadItemImage } from '../api/client'
import type { Category, Item } from '../api/types'
import { PhotoPicker } from '../components/PhotoPicker'

const schema = z.object({
  itemType: z.enum(['LOST', 'FOUND']),
  title: z.string().min(3, 'Title must be at least 3 characters').max(160),
  categoryId: z.string().min(1, 'Choose a category'),
  location: z.string().min(2, 'Enter where the item was lost or found').max(160),
  dateReported: z.string().min(1, 'Choose a date'),
  description: z.string().max(2000).optional(),
})

type FormValues = z.infer<typeof schema>

export function ReportPage() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [error, setError] = useState('')
  const [imageFile, setImageFile] = useState<File | null>(null)
  const [imageError, setImageError] = useState('')

  const categoriesQuery = useQuery({
    queryKey: ['categories'],
    queryFn: async () => (await api.get<Category[]>('/categories')).data,
  })

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      itemType: 'LOST',
      dateReported: new Date().toISOString().slice(0, 10),
    },
  })

  const onSubmit = handleSubmit(async (values) => {
    setError('')
    setImageError('')
    try {
      const imagePath = imageFile ? await uploadItemImage(imageFile) : undefined
      await api.post<Item>('/items', {
        ...values,
        categoryId: Number(values.categoryId),
        description: values.description || undefined,
        imagePath,
      })
      await queryClient.invalidateQueries({ queryKey: ['items'] })
      navigate('/')
    } catch (caught) {
      setError(errorMessage(caught))
    }
  })

  return (
    <div className="mx-auto max-w-3xl">
      <h1 className="text-2xl font-bold">Report an item</h1>
      <p className="mt-1 text-sm text-slate-500">
        Report something you lost or something you found on campus. Found items become match
        candidates for other students immediately.
      </p>

      <form onSubmit={onSubmit} className="card mt-6 grid gap-4 sm:grid-cols-2">
        <div>
          <label htmlFor="itemType" className="label">
            Report type
          </label>
          <select id="itemType" className="input" {...register('itemType')}>
            <option value="LOST">I lost an item</option>
            <option value="FOUND">I found an item</option>
          </select>
        </div>

        <div>
          <label htmlFor="dateReported" className="label">
            Date lost / found
          </label>
          <input id="dateReported" type="date" className="input" {...register('dateReported')} />
          {errors.dateReported && (
            <p className="mt-1 text-xs text-rose-600">{errors.dateReported.message}</p>
          )}
        </div>

        <div className="sm:col-span-2">
          <label htmlFor="title" className="label">
            Title
          </label>
          <input
            id="title"
            className="input"
            placeholder="Black Samsung phone with a cracked screen"
            {...register('title')}
          />
          {errors.title && <p className="mt-1 text-xs text-rose-600">{errors.title.message}</p>}
        </div>

        <div>
          <label htmlFor="categoryId" className="label">
            Category
          </label>
          <select id="categoryId" className="input" {...register('categoryId')}>
            <option value="">Choose a category</option>
            {(categoriesQuery.data ?? []).map((category) => (
              <option key={category.id} value={category.id}>
                {category.name}
              </option>
            ))}
          </select>
          {errors.categoryId && (
            <p className="mt-1 text-xs text-rose-600">{errors.categoryId.message}</p>
          )}
        </div>

        <div>
          <label htmlFor="location" className="label">
            Location
          </label>
          <input
            id="location"
            className="input"
            placeholder="Central library, second floor"
            {...register('location')}
          />
          {errors.location && <p className="mt-1 text-xs text-rose-600">{errors.location.message}</p>}
        </div>

        <div className="sm:col-span-2">
          <label htmlFor="description" className="label">
            Description (optional)
          </label>
          <textarea
            id="description"
            className="input min-h-32"
            placeholder="Colour, brand, distinguishing marks, contents..."
            {...register('description')}
          />
        </div>

        <PhotoPicker
          file={imageFile}
          onFileChange={(file) => {
            setImageFile(file)
            setImageError('')
          }}
          error={imageError}
          disabled={isSubmitting}
        />

        {error && (
          <p className="sm:col-span-2 rounded-lg bg-rose-50 px-3 py-2 text-sm text-rose-700">{error}</p>
        )}

        <div className="flex justify-end gap-2 sm:col-span-2">
          <button type="button" className="button-secondary" onClick={() => navigate('/')}>
            Cancel
          </button>
          <button type="submit" className="button" disabled={isSubmitting}>
            {isSubmitting ? 'Submitting...' : 'Submit report'}
          </button>
        </div>
      </form>
    </div>
  )
}
