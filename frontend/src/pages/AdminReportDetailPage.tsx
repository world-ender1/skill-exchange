import { useEffect, useId, useState } from 'react'
import type { ReactNode } from 'react'
import {
  ArrowLeft,
  BookOpen,
  CalendarClock,
  CheckCheck,
  Flag,
  MapPin,
  MessageCircle,
  MonitorSmartphone,
  Phone,
  Timer,
  X,
} from 'lucide-react'
import { useParams } from 'react-router'

import { Badge } from '@/components/ui/badge'
import { Card, CardContent, CardDescription, CardFooter, CardHeader } from '@/components/ui/card'
import { Separator } from '@/components/ui/separator'
import { apiRequest, toError } from '../api/client'
import type {
  AdminReportDetail,
  AdminReportParticipant,
  AdminReportSession,
  ReportResolution,
  ResolveReportBody,
} from '../api/types'
import { InfoLine, LinkOrText } from '../components/InfoLine'
import { LoadError } from '../components/LoadError'
import { Notice } from '../components/Notice'
import { PageSkeleton } from '../components/PageSkeleton'
import { ReasonDialog } from '../components/ReasonDialog'
import type { Feedback } from '../components/ReasonDialog'
import { TextLink } from '../components/TextLink'
import { formatDateTime, formatMode } from '../format'
import { REPORT_STATUS_BADGE, REPORT_STATUS_LABELS, participantName } from '../reportView'
import { RESOLUTION_LABELS, SESSION_STATUS_BADGE, SESSION_STATUS_LABELS } from '../sessionView'

/** Như S09: có báo cáo mới (response của resolve) thì vẽ luôn; không có (lỗi) thì tải lại báo cáo. */
type OnFinished = (feedback: Feedback, updated?: AdminReportDetail) => void

/**
 * A02 – Chi tiết một báo cáo sự cố (D107, D108, D112). Đây là chỗ duy nhất admin thấy liên hệ của hai người và địa
 * điểm/link của phiên ("tra cứu vi phạm" của NFR-02). Báo cáo không có thì 404, {id} không phải số thì 400: cả hai
 * hiện detail kèm "Thử lại".
 */
export function AdminReportDetailPage() {
  const { id = '' } = useParams()
  // key: sang báo cáo khác thì React tạo lại toàn bộ state, không giữ báo cáo và thông báo của trang trước.
  return <AdminReportDetailContent key={id} id={id} />
}

function AdminReportDetailContent({ id }: { id: string }) {
  const [report, setReport] = useState<AdminReportDetail | null>(null)
  const [loadError, setLoadError] = useState<string | null>(null)
  const [reloadKey, setReloadKey] = useState(0)
  // Đang tải lại sau một lần chốt thất bại: báo cáo cũ vẫn hiện nhưng nút bị khóa (như S09, D113). Báo cáo cũ có
  // thể đã được tab khác chốt, bấm lúc này chỉ nhận thêm một 409.
  const [reloading, setReloading] = useState(false)
  const [feedback, setFeedback] = useState<Feedback | null>(null)

  useEffect(() => {
    let cancelled = false
    apiRequest<AdminReportDetail>(`/api/admin/reports/${encodeURIComponent(id)}`)
      .then((data) => {
        if (!cancelled) {
          setReport(data)
          setLoadError(null)
          setReloading(false)
        }
      })
      .catch((e: unknown) => {
        if (!cancelled) {
          setLoadError(toError(e).message)
          setReloading(false)
        }
      })
    return () => {
      cancelled = true
    }
  }, [id, reloadKey])

  const finish: OnFinished = (next, updated) => {
    setFeedback(next)
    if (updated) {
      setReport(updated) // resolve trả báo cáo mới (D107): không cần gọi lại GET
    } else {
      setReloading(true)
      setReloadKey((k) => k + 1) // 409 do tab khác vừa chốt: tải lại để thấy kết quả của tab kia
    }
  }

  let content: ReactNode
  if (loadError) {
    content = <LoadError message={loadError} onRetry={() => { setLoadError(null); setReloadKey((k) => k + 1) }} />
  } else if (!report) {
    content = <PageSkeleton label="Đang tải báo cáo" />
  } else {
    content = (
      <>
        <ReportCard report={report} />
        <SessionCard session={report.session} />
        {report.status === 'OPEN' && <ResolveCard report={report} locked={reloading} onFinished={finish} />}
      </>
    )
  }

  return (
    <div className="flex flex-col gap-6">
      <TextLink to="/admin/reports" className="inline-flex w-fit items-center gap-1 text-sm">
        <ArrowLeft className="size-4" aria-hidden="true" />
        Báo cáo sự cố
      </TextLink>
      {feedback && <Notice kind={feedback.kind}>{feedback.text}</Notice>}
      {content}
    </div>
  )
}

// ---------- Báo cáo ----------

function ReportCard({ report }: { report: AdminReportDetail }) {
  return (
    <Card>
      <CardHeader className="flex flex-wrap items-start justify-between gap-3">
        <h1 className="text-2xl">Báo cáo #{report.id}</h1>
        <Badge variant={REPORT_STATUS_BADGE[report.status]}>{REPORT_STATUS_LABELS[report.status]}</Badge>
      </CardHeader>
      <CardContent className="flex flex-col gap-4">
        <div className="flex flex-col gap-2">
          <InfoLine icon={<Flag />} label="Người báo cáo">{report.reporter.fullName}</InfoLine>
          <InfoLine icon={<CalendarClock />} label="Gửi lúc">{formatDateTime(report.createdAt)}</InfoLine>
        </div>
        <div className="flex flex-col gap-1 text-sm break-words">
          <p className="font-medium">Lý do</p>
          {/* pre-line: giữ xuống dòng sinh viên đã gõ, vẫn tự ngắt dòng dài. */}
          <p className="whitespace-pre-line">{report.reason}</p>
        </div>
        {report.resolution && <ResolutionBox report={report} result={report.resolution} />}
      </CardContent>
    </Card>
  )
}

/** Báo cáo RESOLVED: kết quả, ghi chú, người chốt, lúc chốt (D112). CHECK của DB bảo đảm đủ các cột này. */
function ResolutionBox({ report, result }: { report: AdminReportDetail; result: ReportResolution }) {
  return (
    <div className="flex flex-col gap-1 rounded-lg bg-muted p-3 text-sm break-words">
      <p className="font-medium">Đã chốt phiên: {RESOLUTION_LABELS[result]}</p>
      {report.adminNote && (
        <p className="whitespace-pre-line"><span className="font-medium">Ghi chú:</span> {report.adminNote}</p>
      )}
      {report.resolvedBy && <p><span className="font-medium">Người chốt:</span> {report.resolvedBy.fullName}</p>}
      {report.resolvedAt && <p>Lúc {formatDateTime(report.resolvedAt)}</p>}
    </div>
  )
}

// ---------- Phiên bị báo cáo ----------

function SessionCard({ session }: { session: AdminReportSession }) {
  const firstCompletedName = participantName(session, session.firstCompletedBy)
  const { sender, receiver } = session

  return (
    <Card>
      <CardHeader className="flex flex-wrap items-start justify-between gap-3">
        <h2 className="text-lg">Phiên #{session.id}</h2>
        <div className="flex flex-wrap gap-2">
          <Badge variant="outline">{session.type === 'TWO_WAY' ? 'Hai chiều' : 'Một chiều'}</Badge>
          <Badge variant={SESSION_STATUS_BADGE[session.status]}>{SESSION_STATUS_LABELS[session.status]}</Badge>
        </div>
      </CardHeader>

      <CardContent className="flex flex-col gap-5">
        <div className="flex flex-col gap-2">
          {/* Người gửi yêu cầu học senderLearnSkill; người nhận chỉ học khi phiên hai chiều (như S08, S09). */}
          <InfoLine icon={<BookOpen />} label={`${sender.fullName} học`}>{session.senderLearnSkill.name}</InfoLine>
          {session.receiverLearnSkill && (
            <InfoLine icon={<BookOpen />} label={`${receiver.fullName} học`}>
              {session.receiverLearnSkill.name}
            </InfoLine>
          )}
          <InfoLine icon={<CalendarClock />} label="Thời điểm">
            {formatDateTime(session.startAt)} ({session.durationMinutes} phút)
          </InfoLine>
          <InfoLine icon={<MonitorSmartphone />} label="Hình thức">{formatMode(session.mode)}</InfoLine>
          {session.locationOrLink && (
            <InfoLine icon={<MapPin />} label="Địa điểm/link"><LinkOrText value={session.locationOrLink} /></InfoLine>
          )}
          {session.startedAt && (
            <InfoLine icon={<Timer />} label="Bắt đầu lúc">{formatDateTime(session.startedAt)}</InfoLine>
          )}
          {firstCompletedName && (
            <InfoLine icon={<CheckCheck />} label="Bấm hoàn thành trước">{firstCompletedName}</InfoLine>
          )}
        </div>

        <Separator />

        {/* NFR-02: liên hệ của cả hai người chỉ có ở đây, để admin tra cứu khi xử lý báo cáo (D108). */}
        <div className="grid gap-5 sm:grid-cols-2">
          <ContactSection person={sender} />
          <ContactSection person={receiver} />
        </div>
      </CardContent>
    </Card>
  )
}

function ContactSection({ person }: { person: AdminReportParticipant }) {
  const titleId = useId()
  return (
    <section className="flex flex-col gap-2" aria-labelledby={titleId}>
      <h3 id={titleId} className="text-base break-words">Liên hệ {person.fullName}</h3>
      <InfoLine icon={<Phone />} label="Điện thoại">{person.phone ?? <NotDeclared />}</InfoLine>
      <InfoLine icon={<MessageCircle />} label="Liên hệ khác">{person.contactInfo ?? <NotDeclared />}</InfoLine>
    </section>
  )
}

function NotDeclared() {
  return <span className="text-muted-foreground">Chưa khai báo</span>
}

// ---------- Chốt phiên ----------

type ResolveCardProps = {
  report: AdminReportDetail
  /** Trang đang tải lại báo cáo sau một lần chốt thất bại: khóa nút. */
  locked: boolean
  onFinished: OnFinished
}

/**
 * Hai cách chốt báo cáo OPEN (D107). Thẻ đứng cuối trang: admin đọc lý do và phiên trước rồi mới chốt. Ghi chú bắt
 * buộc ở cả hai hướng nhưng do backend kiểm ("Chưa nhập ghi chú" hiện dưới ô); giao diện không kiểm lặp (D112).
 */
function ResolveCard({ report, locked, onFinished }: ResolveCardProps) {
  const sessionId = report.session.id

  const resolve = (resolution: ReportResolution) => (note: string) => {
    const body: ResolveReportBody = { resolution, note }
    return apiRequest<AdminReportDetail>(`/api/admin/reports/${report.id}/resolve`, { method: 'POST', body })
  }

  return (
    <Card>
      <CardHeader>
        <h2 className="text-lg">Chốt phiên</h2>
        {/* Ghi chú không chỉ admin đọc: S09 hiện nó cho hai người tham gia (D111), nên nói trước ở đây. */}
        <CardDescription>
          Hai bên không thống nhất buổi học đã diễn ra. Chọn cách chốt và ghi lý do; ghi chú hiện ở chi tiết phiên của
          cả hai bên.
        </CardDescription>
      </CardHeader>
      <CardFooter className="flex flex-wrap gap-2">
        <ReasonDialog<AdminReportDetail>
          triggerIcon={<CheckCheck aria-hidden="true" />} triggerLabel="Chốt hoàn thành" disabled={locked}
          title={`Chốt hoàn thành phiên #${sessionId}`}
          description={'Phiên chuyển sang Hoàn thành, hai bên đánh giá được nhau. '
            + 'Ghi chú hiện ở chi tiết phiên của cả hai bên. Chốt rồi thì không đổi được.'}
          fieldLabel="Ghi chú" fieldName="note"
          submitLabel="Chốt hoàn thành" submitVariant="default" successText="Đã chốt hoàn thành phiên."
          send={resolve('SESSION_COMPLETED')} onFinished={onFinished} />
        <ReasonDialog<AdminReportDetail>
          triggerIcon={<X aria-hidden="true" />} triggerLabel="Chốt hủy phiên" disabled={locked}
          title={`Chốt hủy phiên #${sessionId}`}
          description={'Phiên chuyển sang Đã hủy và được tính vào tỉ lệ hoàn thành của cả hai bên. '
            + 'Ghi chú hiện ở chi tiết phiên của cả hai bên, cũng là lý do hủy. Chốt rồi thì không đổi được.'}
          fieldLabel="Ghi chú" fieldName="note"
          submitLabel="Chốt hủy phiên" submitVariant="destructive" successText="Đã chốt hủy phiên."
          send={resolve('SESSION_CANCELLED')} onFinished={onFinished} />
      </CardFooter>
    </Card>
  )
}
