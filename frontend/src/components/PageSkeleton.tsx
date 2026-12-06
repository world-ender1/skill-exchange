import { Skeleton } from '@/components/ui/skeleton'

/**
 * Khung xám giữ chỗ trong lúc tải, thay chữ "Đang tải…" (kế hoạch tuần 6, bước 1).
 * aria-busy báo cho trình đọc màn hình biết vùng này đang tải.
 * role="status": div không có role thì trình đọc màn hình bỏ qua aria-label; status là vùng thông báo trạng thái,
 * được đọc ra mà không lấy mất tiêu điểm (kế hoạch tuần 8, bước 7, TC538).
 */
export function PageSkeleton({ label = 'Đang tải' }: { label?: string }) {
  return (
    <div role="status" aria-busy="true" aria-label={label} className="flex flex-col gap-4">
      <Skeleton className="h-8 w-48" />
      <Skeleton className="h-40 w-full" />
      <Skeleton className="h-40 w-full" />
    </div>
  )
}
