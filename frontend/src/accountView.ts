// Luật hiển thị của A03 Quản lý tài khoản (D109, D110, D112; kế hoạch tuần 7 bước 10). Hàm thuần, không đụng React
// hay API, để chạy thử được bằng Node như reportView.ts. Chỉ import kiểu (import type) nên Node chạy thẳng file .ts này.
//
// Mọi thứ ở đây chỉ để giao diện dễ dùng; khóa, mở khóa và trạng thái sau mở khóa do backend quyết (D109).
import type { AdminUserItem, UserStatus } from './api/types'

/** Cùng chữ với ô lọc trạng thái của A03 (D112). */
export const ACCOUNT_STATUS_LABELS: Record<UserStatus, string> = {
  ACTIVE: 'Đang hoạt động',
  PENDING_VERIFICATION: 'Chưa xác thực',
  LOCKED: 'Đã khóa',
}

/** Chưa xác thực là trạng thái chờ, màu hổ phách như "Chờ xử lý"; đã khóa màu đỏ như nút "Khóa". */
export const ACCOUNT_STATUS_BADGE = {
  ACTIVE: 'success',
  PENDING_VERIFICATION: 'warning',
  LOCKED: 'destructive',
} as const satisfies Record<UserStatus, string>

export type AccountAction = 'lock' | 'unlock'

/**
 * Nút của một tài khoản theo bảng 5.3 (phần tài khoản): ACTIVE, PENDING_VERIFICATION khóa được; LOCKED chỉ mở khóa
 * được. Danh sách chỉ có sinh viên (D110), nên không có ô ADMIN.
 */
export function accountAction(status: UserStatus): AccountAction {
  return status === 'LOCKED' ? 'unlock' : 'lock'
}

/**
 * Trạng thái sau khi mở khóa, để hộp thoại báo trước (R06): đã xác thực email thì ACTIVE, chưa thì
 * PENDING_VERIFICATION. Backend tự tính lại từ email_verified_at; trang hiện trạng thái thật lấy từ response.
 */
export function unlockTarget(user: Pick<AdminUserItem, 'emailVerifiedAt'>): UserStatus {
  return user.emailVerifiedAt === null ? 'PENDING_VERIFICATION' : 'ACTIVE'
}
