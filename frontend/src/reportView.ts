// Luật hiển thị của A02 Xử lý báo cáo sự cố (D107, D108, D112; kế hoạch tuần 7 bước 9). Hàm thuần, không đụng React
// hay API, để chạy thử được bằng Node như sessionView.ts. Chỉ import kiểu (import type) nên Node chạy thẳng file .ts này.
import type { PersonRef, ReportStatus } from './api/types'

export const REPORT_STATUS_LABELS: Record<ReportStatus, string> = {
  OPEN: 'Chờ xử lý',
  RESOLVED: 'Đã xử lý',
}

/** Chờ xử lý cùng màu hổ phách với phiên "Chờ xác nhận"; đã xử lý là trạng thái cuối, màu xám như phiên đã hủy. */
export const REPORT_STATUS_BADGE = {
  OPEN: 'warning',
  RESOLVED: 'secondary',
} as const satisfies Record<ReportStatus, string>

type Participants = { sender: PersonRef; receiver: PersonRef }

/**
 * Tên người tham gia theo mã người dùng, ví dụ firstCompletedBy của phiên. Mã không thuộc hai người (hoặc null) thì
 * trả null: giao diện bỏ dòng đó thay vì đoán tên.
 */
export function participantName({ sender, receiver }: Participants, userId: number | null): string | null {
  if (userId === sender.id) {
    return sender.fullName
  }
  if (userId === receiver.id) {
    return receiver.fullName
  }
  return null
}
