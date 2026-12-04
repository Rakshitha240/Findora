import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { z } from 'zod'
import { errorMessage } from '../api/client'
import { useAuth } from '../auth/AuthContext'

const schema = z.object({
  username: z.string().min(3, 'Username must be at least 3 characters'),
  password: z.string().min(8, 'Password must be at least 8 characters'),
  fullName: z.string().min(2, 'Enter your full name'),
  email: z.string().email('Enter a valid email').optional().or(z.literal('')),
  phone: z.string().optional(),
  studentId: z.string().optional(),
})

type FormValues = z.infer<typeof schema>

export function RegisterPage() {
  const { register: registerUser } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) })

  const onSubmit = handleSubmit(async (values) => {
    setError('')
    try {
      await registerUser({
        username: values.username.trim(),
        password: values.password,
        fullName: values.fullName.trim(),
        email: values.email || undefined,
        phone: values.phone || undefined,
        studentId: values.studentId || undefined,
      })
      navigate('/')
    } catch (caught) {
      setError(errorMessage(caught))
    }
  })

  return (
    <div className="mx-auto flex min-h-screen max-w-2xl items-center px-4 py-10">
      <div className="w-full">
        <h1 className="text-3xl font-bold">Create your student account</h1>
        <p className="mt-1 text-sm text-slate-500">
          Register once to report items, search the campus catalogue and submit claims.
        </p>

        <form onSubmit={onSubmit} className="card mt-6 grid gap-4 sm:grid-cols-2">
          <div>
            <label htmlFor="username" className="label">
              Username
            </label>
            <input id="username" className="input" {...register('username')} />
            {errors.username && <p className="mt-1 text-xs text-rose-600">{errors.username.message}</p>}
          </div>

          <div>
            <label htmlFor="password" className="label">
              Password
            </label>
            <input id="password" type="password" className="input" {...register('password')} />
            {errors.password && <p className="mt-1 text-xs text-rose-600">{errors.password.message}</p>}
          </div>

          <div className="sm:col-span-2">
            <label htmlFor="fullName" className="label">
              Full name
            </label>
            <input id="fullName" className="input" {...register('fullName')} />
            {errors.fullName && <p className="mt-1 text-xs text-rose-600">{errors.fullName.message}</p>}
          </div>

          <div>
            <label htmlFor="email" className="label">
              Email (optional)
            </label>
            <input id="email" type="email" className="input" {...register('email')} />
            {errors.email && <p className="mt-1 text-xs text-rose-600">{errors.email.message}</p>}
          </div>

          <div>
            <label htmlFor="phone" className="label">
              Phone (optional)
            </label>
            <input id="phone" className="input" {...register('phone')} />
          </div>

          <div className="sm:col-span-2">
            <label htmlFor="studentId" className="label">
              Student ID (optional)
            </label>
            <input id="studentId" className="input" {...register('studentId')} />
          </div>

          {error && (
            <p className="sm:col-span-2 rounded-lg bg-rose-50 px-3 py-2 text-sm text-rose-700">
              {error}
            </p>
          )}

          <div className="flex items-center justify-between sm:col-span-2">
            <Link to="/login" className="text-sm font-semibold text-indigo-600">
              Back to sign in
            </Link>
            <button type="submit" className="button" disabled={isSubmitting}>
              {isSubmitting ? 'Creating account...' : 'Create account'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
