import { useEffect, useState } from 'react'
import type { ReactNode } from 'react'
import { CalendarClock, ChevronRight, Flag, Gavel, MessageSquare, Users } from 'lucide-react'
import { Link } from 'react-router'

import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardFooter, CardHeader } from '@/components/ui/card'
import { NativeSelect, NativeSelectOption } from '@/components/ui/native-select'
import { apiRequest, toError } from '../api/client'
import type { AdminReportItem, ReportStatus } from '../api/types'
import { Field } from '../components/Field'
import { InfoLine } from '../components/InfoLine'
import { LoadError } from '../components/LoadError'
import { PageSkeleton } from '../components/PageSkeleton'
import { formatDateTime } from '../format'
import { REPORT_STATUS_BADGE, REPORT_STATUS_LABELS } from '../reportView'
import { RESOLUTION_LABELS } from '../sessionView'

/** "" = Tất cả: không gửi status, backend trả mọi báo cáo (D108). */
type Filter = ReportStatus | ''

const EMPTY_TEXT: Record<Filter, string> = {
  OPEN: 'Không có báo cáo nào chờ xử lý.',
  RESOLVED: 'Không có báo cáo nào đã xử lý.',
  '': 'Chưa có báo cáo nào.',
}

/**
 * A02 – Hàng đợi báo cáo sự cố (D108, D112). Mặc định chỉ báo cáo chờ xử lý: đó là việc admin cần làm. Bộ lọc gọi
 * API với status như S09, không lọc ở giao diện. Danh sách không có liên hệ, địa điểm/link (API không trả, NFR-02):
 * admin mở trang chi tiết để xem.
 */
export function AdminReportsPage() {
  const [status, setStatus] = useState<Filter>('OPEN')
  const query = status ? `?status=${status}` : ''

  // Ghi kèm query đã tải: đổi bộ lọc thì kết quả cũ (query khác) coi như chưa tải, hiện khung đang tải (như S09).
  const [result, setResult] = useState<{ query: string; items?: AdminReportItem[]; error?: string } | null>(null)
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let cancelled = false
    apiRequest<AdminReportItem[]>(`/api/admin/reports${query}`)
      .then((items) => {
        if (!cancelled) setResult({ query, items })
      })
      .catch((e: unknown) => {
        if (!cancelled) setResult({ query, error: toError(e).message })
      })
    return () => {
      cancelled = true
    }
  }, [query, reloadKey])

  let content: ReactNode
  if (!result || result.query !== query) {
    content = <PageSkeleton label="Đang tải báo cáo" />
  } else if (result.error || !result.items) {
    content = (
      <LoadError message={result.error ?? ''} onRetry={() => { setResult(null); setReloadKey((k) => k + 1) }} />
    )
  } else if (result.items.length === 0) {
    content = <p className="text-muted-foreground">{EMPTY_TEXT[status]}</p>
  } else {
    content = result.items.map((item) => <ReportCard key={item.id} item={item} />)
  }

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <h1>Báo cáo sự cố</h1>
        <Field label="Trạng thái" className="w-full sm:w-48">
          <NativeSelect className="w-full" value={status} onChange={(e) => setStatus(e.target.value as Filter)}>
            <NativeSelectOption value="OPEN">{REPORT_STATUS_LABELS.OPEN}</NativeSelectOption>
            <NativeSelectOption value="RESOLVED">{REPORT_STATUS_LABELS.RESOLVED}</NativeSelectOption>
            <NativeSelectOption value="">Tất cả</NativeSelectOption>
          </NativeSelect>
        </Field>
      </div>
      <div className="flex flex-col gap-4">{content}</div>
    </div>
  )
}

function ReportCard({ item }: { item: AdminReportItem }) {
  const { session } = item

  return (
    <Card>
      <CardHeader className="flex flex-wrap items-start justify-between gap-3">
        <div className="flex min-w-0 flex-col">
          <h2 className="text-lg">Báo cáo #{item.id}</h2>
          <span className="text-sm text-muted-foreground">Phiên #{session.id}</span>
        </div>
        <Badge variant={REPORT_STATUS_BADGE[item.status]}>{REPORT_STATUS_LABELS[item.status]}</Badge>
      </CardHeader>

      {/* Tên người không có link: S06 chỉ dành cho sinh viên, admin mở sẽ bị chuyển về /admin/skills (D76). */}
      <CardContent className="flex flex-col gap-2">
        <InfoLine icon={<Users />} label="Người tham gia">
          {session.sender.fullName} và {session.receiver.fullName}
        </InfoLine>
        <InfoLine icon={<Flag />} label="Người báo cáo">{item.reporter.fullName}</InfoLine>
        <InfoLine icon={<CalendarClock />} label="Gửi lúc">{formatDateTime(item.createdAt)}</InfoLine>
        <InfoLine icon={<MessageSquare />} label="Lý do">{item.reason}</InfoLine>
        {item.resolution && (
          <InfoLine icon={<Gavel />} label="Kết quả">{RESOLUTION_LABELS[item.resolution]}</InfoLine>
        )}
      </CardContent>

      <CardFooter className="justify-end border-t">
        <Button asChild size="sm" variant="outline">
          {/* aria-label: mỗi nút có tên riêng, trình đọc màn hình không nghe năm lần "Xem" giống hệt nhau. */}
          <Link to={`/admin/reports/${item.id}`} aria-label={`Xem báo cáo #${item.id}`}>
            Xem
            <ChevronRight aria-hidden="true" />
          </Link>
        </Button>
      </CardFooter>
    </Card>
  )
}
