export type Role = 'STUDENT' | 'ADMIN'
export type ItemType = 'LOST' | 'FOUND'
export type ItemStatus = 'ACTIVE' | 'PENDING_CLAIM' | 'RETURNED' | 'CLOSED' | 'ARCHIVED'
export type ClaimStatus = 'PENDING' | 'APPROVED' | 'REJECTED'

export interface User {
  id: number
  username: string
  fullName: string
  email?: string
  phone?: string
  studentId?: string
  role: Role
}

export interface AuthResponse {
  token: string
  user: User
}

export interface Category {
  id: number
  name: string
  parentId: number | null
  description?: string
}

export interface Item {
  id: number
  itemType: ItemType
  title: string
  description?: string
  categoryId: number
  categoryName?: string
  location: string
  dateReported: string
  imagePath?: string
  status: ItemStatus
  reporterId: number
  reporterName?: string
  createdAt: string
}

export interface Claim {
  id: number
  foundItemId: number
  foundItemTitle?: string
  lostItemId?: number
  claimantId: number
  claimantName?: string
  message?: string
  status: ClaimStatus
  createdAt: string
  decidedAt?: string
  decisionNote?: string
}

export interface Match {
  lostItemId: number
  foundItemId: number
  title: string
  description?: string
  categoryName?: string
  location: string
  dateReported: string
  lostImagePath?: string
  foundImagePath?: string
  score: number
  factors: Record<string, number>
}

export interface DashboardStats {
  totalItems: number
  activeItems: number
  lostItems: number
  foundItems: number
  pendingClaims: number
  approvedClaims: number
  rejectedClaims: number
  returnedItems: number
  totalUsers: number
}

export interface UndoResult {
  undone: boolean
  description: string
}
