import { useEffect, useId, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import {
  ArrowLeft,
  BookOpen,
  CalendarClock,
  Check,
  CheckCheck,
  Flag,
  GraduationCap,
  Loader2,
  MapPin,
  MessageCircle,
  MonitorSmartphone,
  Phone,
  Play,
  Star,
  Timer,
  UserRound,
  X,
} from 'lucide-react'
import { useParams } from 'react-router'

import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardFooter, CardHeader } from '@/components/ui/card'
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog'
import { Separator } from '@/components/ui/separator'
import { Textarea } from '@/components/ui/textarea'
import { cn } from '@/lib/utils'
import { apiRequest, toError } from '../api/client'
import type {
  CreateReviewBody,
  ReportResponse,
  ReviewResponse,
  SessionDetail,
  SessionResolution,
  SessionStatus,
} from '../api/types'
import { Field } from '../components/Field'
import { InfoLine, LinkOrText } from '../components/InfoLine'
import { LoadError } from '../components/LoadError'
import { Notice } from '../components/Notice'
import { PageSkeleton } from '../components/PageSkeleton'
import { RatingInput } from '../components/RatingInput'
import { TextLink } from '../components/TextLink'
import { formatDateTime, formatMode } from '../format'
import {
  PROGRESS_STEPS,
  RESOLUTION_LABELS,
  SESSION_STATUS_BADGE,
  SESSION_STATUS_LABELS,
  canStartAt,
  progressIndex,
  sessionActions,
  startOpensAt,
  viewerSkills,
} from '../sessionView'

/** Kết quả của một lần bấm nút, hiện ở đầu trang. */
type Feedback = { kind: 'success' | 'error'; text: string }

/**
 * Báo kết quả một thao tác lên trang. updated: SessionDetail mới do API trả (start, complete, cancel; D93), có thì
 * vẽ luôn; không có (báo cáo, đánh giá, hoặc lỗi) thì tải lại phiên.
 */
type OnFinished = (feedback: Feedback, updated?: SessionDetail) => void

/**
 * S09 – Chi tiết phiên (D92–D95; wireframe TK 6.3). Chỉ hai người tham gia xem được: người khác nhận 403, phiên không
 * có thì 404, {id} không phải số thì 400; cả ba hiện detail kèm "Thử lại".
 */
export function SessionDetailPage() {
  const { id = '' } = useParams()
  // key: sang phiên khác thì React tạo lại toàn bộ state (phiên, thông báo), không giữ lại của phiên trước.
  return <SessionDetailContent key={id} id={id} />
}

function SessionDetailContent({ id }: { id: string }) {
  const [session, setSession] = useState<SessionDetail | null>(null)
  const [loadError, setLoadError] = useState<string | null>(null)
  const [reloadKey, setReloadKey] = useState(0)
  // Đang tải lại sau một thao tác: phiên cũ vẫn hiện nhưng mọi nút bị khóa (D113). Nút của phiên cũ có thể không còn
  // đúng (bên kia vừa đổi trạng thái), bấm lúc này chỉ nhận thêm một 409.
  const [reloading, setReloading] = useState(false)
  const [feedback, setFeedback] = useState<Feedback | null>(null)

  useEffect(() => {
    let cancelled = false
    apiRequest<SessionDetail>(`/api/sessions/${encodeURIComponent(id)}`)
      .then((data) => {
        if (!cancelled) {
          setSession(data)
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
      setSession(updated) // D93: response đã là phiên mới, không cần gọi lại GET
    } else {
      setReloading(true)
      setReloadKey((k) => k + 1) // phiên cũ vẫn hiện tới khi có bản mới, trang không nháy
    }
  }

  let content: ReactNode
  if (loadError) {
    content = <LoadError message={loadError} onRetry={() => { setLoadError(null); setReloadKey((k) => k + 1) }} />
  } else if (!session) {
    content = <PageSkeleton label="Đang tải phiên" />
  } else {
    content = <SessionPanel session={session} reloading={reloading} onFinished={finish} />
  }

  return (
    <div className="flex flex-col gap-6">
      <TextLink to="/sessions" className="inline-flex w-fit items-center gap-1 text-sm">
        <ArrowLeft className="size-4" aria-hidden="true" />
        Phiên của tôi
      </TextLink>
      {feedback && <Notice kind={feedback.kind}>{feedback.text}</Notice>}
      {content}
    </div>
  )
}

// ---------- Nội dung phiên ----------

type SessionPanelProps = {
  session: SessionDetail
  /** Trang đang tải lại phiên sau một thao tác: khóa mọi nút (D113). */
  reloading: boolean
  onFinished: OnFinished
}

function SessionPanel({ session, reloading, onFinished }: SessionPanelProps) {
  const [busy, setBusy] = useState(false)
  // Một cờ cho mọi nút: đang gửi một thao tác, hoặc đang chờ phiên mới sau thao tác đó.
  const locked = busy || reloading
  // Giờ hiện tại để khóa/mở nút "Bắt đầu". Đọc đồng hồ lúc vẽ thì mỗi lần vẽ ra một giá trị khác (luật purity),
  // nên giữ trong state và cập nhật mỗi 30 giây: để trang mở thì nút tự mở khi tới mốc, không cần F5.
  const [now, setNow] = useState(() => new Date())
  useEffect(() => {
    const timer = setInterval(() => setNow(new Date()), 30_000)
    return () => clearInterval(timer)
  }, [])
  const ids = useId() // tiền tố id: nối chữ "Mở lúc" với nút, tiêu đề với vùng liên hệ
  const startHintId = `${ids}-start-hint`
  const contactTitleId = `${ids}-contact`

  const { partner } = session
  const { youLearn, youTeach } = viewerSkills(session)
  const actions = sessionActions(session)
  const startOpen = canStartAt(session.startAt, now)
  const hasButtons = actions.start || actions.complete || actions.confirm || actions.cancel || actions.report
    || actions.review
  const guide = guideText(session)

  /** Bắt đầu, Hoàn thành, Xác nhận hoàn thành: POST không có body, bấm là gửi ngay. */
  async function post(action: 'start' | 'complete') {
    // "Bắt đầu" chưa tới giờ chỉ có aria-disabled (Tab vẫn tới được), nên Enter, Space, chuột vẫn gọi vào đây.
    if (action === 'start' && !startOpen) {
      return
    }
    setBusy(true)
    try {
      const updated = await apiRequest<SessionDetail>(`/api/sessions/${session.id}/${action}`, { method: 'POST' })
      const text = action === 'start'
        ? 'Đã bắt đầu phiên.'
        : updated.status === 'COMPLETED' ? 'Phiên đã hoàn thành.' : 'Đã báo hoàn thành.'
      onFinished({ kind: 'success', text }, updated)
    } catch (e) {
      // 409 khi bên kia vừa đổi trạng thái (vừa hủy, vừa báo cáo...): detail nói lý do, phiên tải lại cho thấy kết quả.
      onFinished({ kind: 'error', text: toError(e).message })
    } finally {
      setBusy(false)
    }
  }

  const cancelSession = (reason: string) =>
    apiRequest<SessionDetail>(`/api/sessions/${session.id}/cancel`, { method: 'POST', body: { reason } })

  // reports chỉ trả báo cáo vừa tạo (D94), không trả phiên: trả null để trang tải lại phiên.
  const sendReport = async (reason: string) => {
    await apiRequest<ReportResponse>(`/api/sessions/${session.id}/reports`, { method: 'POST', body: { reason } })
    return null
  }

  return (
    <Card>
      <CardHeader className="flex flex-wrap items-start justify-between gap-3">
        <div className="flex min-w-0 flex-col gap-1">
          <h1 className="text-2xl">Phiên #{session.id}</h1>
          <p className="break-words text-muted-foreground">
            {session.receiverLearnSkill
              ? `${session.senderLearnSkill.name} ↔ ${session.receiverLearnSkill.name}`
              : session.senderLearnSkill.name}
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Badge variant="outline">{session.type === 'TWO_WAY' ? 'Hai chiều' : 'Một chiều'}</Badge>
          <Badge variant={SESSION_STATUS_BADGE[session.status]}>{SESSION_STATUS_LABELS[session.status]}</Badge>
        </div>
      </CardHeader>

      <CardContent className="flex flex-col gap-5">
        {session.status === 'CANCELLED' ? <CancelledBox session={session} /> : <SessionProgress status={session.status} />}
        {session.resolution && <ResolutionBox resolution={session.resolution} />}

        <div className="flex flex-col gap-2">
          <InfoLine icon={<UserRound />} label="Học cùng">
            <TextLink to={`/users/${partner.id}`}>{partner.fullName}</TextLink>
          </InfoLine>
          {youLearn && <InfoLine icon={<BookOpen />} label="Bạn học">{youLearn}</InfoLine>}
          {youTeach && <InfoLine icon={<GraduationCap />} label="Bạn dạy">{youTeach}</InfoLine>}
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
          {session.completedAt && (
            <InfoLine icon={<CheckCheck />} label="Hoàn thành lúc">{formatDateTime(session.completedAt)}</InfoLine>
          )}
        </div>

        <Separator />

        {/* NFR-02: liên hệ chỉ có ở chi tiết phiên, cho hai người tham gia, ở mọi trạng thái (D92). */}
        <section className="flex flex-col gap-2" aria-labelledby={contactTitleId}>
          <h2 id={contactTitleId} className="text-base break-words">Liên hệ {partner.fullName}</h2>
          <InfoLine icon={<Phone />} label="Điện thoại">{partner.phone ?? <NotDeclared />}</InfoLine>
          <InfoLine icon={<MessageCircle />} label="Liên hệ khác">{partner.contactInfo ?? <NotDeclared />}</InfoLine>
        </section>

        <p className="text-xs text-muted-foreground">Tạo lúc {formatDateTime(session.createdAt)}</p>
      </CardContent>

      {(guide || session.openReport || hasButtons) && (
        <CardFooter className="flex flex-col items-start gap-3 border-t">
          {/* Báo cáo mở thay cho dòng hướng dẫn: không có lý do vì lý do chỉ dành cho admin (D92). */}
          {session.openReport ? (
            <Notice kind="info">
              {session.openReport.reportedByMe ? 'Bạn' : partner.fullName} đã gửi báo cáo sự cố lúc{' '}
              {formatDateTime(session.openReport.createdAt)}, phiên đang chờ quản trị viên xử lý.
            </Notice>
          ) : (
            guide && <p>{guide}</p>
          )}

          {/* Nút theo bảng 2.3 (sessionActions); backend vẫn kiểm lại mọi quyền và luật (spec 6.3). */}
          {hasButtons && (
            <div className="flex flex-wrap items-center gap-2">
              {actions.start && (
                <>
                  {/* Chưa tới giờ: aria-disabled thay cho disabled (D113). Nút disabled bị Tab bỏ qua, nên người dùng
                      bàn phím không bao giờ nghe được câu "Mở lúc …" mà aria-describedby nối vào. */}
                  <Button size="sm" onClick={() => post('start')} disabled={locked}
                          aria-disabled={startOpen ? undefined : true}
                          aria-describedby={startOpen ? undefined : startHintId}
                          className="aria-disabled:cursor-not-allowed aria-disabled:opacity-50">
                    <BusyIcon busy={busy} icon={<Play aria-hidden="true" />} />
                    Bắt đầu
                  </Button>
                  {!startOpen && (
                    <span id={startHintId} className="text-sm text-muted-foreground">
                      Mở lúc {formatDateTime(startOpensAt(session.startAt).toISOString())}
                    </span>
                  )}
                </>
              )}
              {actions.complete && (
                <Button size="sm" onClick={() => post('complete')} disabled={locked}>
                  <BusyIcon busy={busy} icon={<Check aria-hidden="true" />} />
                  Hoàn thành
                </Button>
              )}
              {actions.confirm && (
                <Button size="sm" onClick={() => post('complete')} disabled={locked}>
                  <BusyIcon busy={busy} icon={<CheckCheck aria-hidden="true" />} />
                  Xác nhận hoàn thành
                </Button>
              )}
              {actions.cancel && (
                <ReasonDialog
                  triggerIcon={<X aria-hidden="true" />} triggerLabel="Hủy phiên" disabled={locked}
                  title="Hủy phiên"
                  description={session.status === 'IN_PROGRESS'
                    ? 'Phiên đã bắt đầu: hủy lúc này được tính vào tỉ lệ hoàn thành của cả hai bên.'
                    : 'Phiên chưa bắt đầu: hủy lúc này không tính vào tỉ lệ hoàn thành.'}
                  submitLabel="Hủy phiên" submitVariant="destructive" successText="Đã hủy phiên."
                  send={cancelSession} onFinished={onFinished} />
              )}
              {actions.report && (
                <ReasonDialog
                  triggerIcon={<Flag aria-hidden="true" />} triggerLabel="Báo cáo sự cố" disabled={locked}
                  title="Báo cáo sự cố"
                  description={`Dùng khi bạn và ${partner.fullName} không thống nhất buổi học đã diễn ra. `
                    + 'Chỉ quản trị viên đọc lý do và chốt phiên.'}
                  submitLabel="Gửi báo cáo" submitVariant="default" successText="Đã gửi báo cáo sự cố."
                  send={sendReport} onFinished={onFinished} />
              )}
              {actions.review && (
                <ReviewDialog sessionId={session.id} partnerName={partner.fullName} disabled={locked}
                              onFinished={onFinished} />
              )}
            </div>
          )}

          {/* SessionDetail chỉ cho biết đã đánh giá hay chưa, không có nội dung đã viết (D111). */}
          {session.myReviewed && <p className="text-sm text-muted-foreground">Bạn đã đánh giá phiên này.</p>}
        </CardFooter>
      )}
    </Card>
  )
}

/** Dòng hướng dẫn ở chân thẻ theo trạng thái và vai trò (kế hoạch bước 11). Phiên đã hủy có hộp riêng. */
function guideText(session: SessionDetail): string | null {
  const name = session.partner.fullName
  switch (session.status) {
    case 'SCHEDULED':
      return 'Một trong hai bạn bấm Bắt đầu khi buổi học diễn ra.'
    case 'IN_PROGRESS':
      return 'Học xong thì một trong hai bạn bấm Hoàn thành, bên kia xác nhận.'
    case 'WAITING_CONFIRMATION':
      return session.myCompleted
        ? `Bạn đã bấm Hoàn thành, đang chờ ${name} xác nhận.`
        : `${name} đã bấm Hoàn thành. Bạn xác nhận buổi học đã diễn ra?` // câu của wireframe S09
    case 'COMPLETED':
      return 'Phiên đã hoàn thành.'
    case 'CANCELLED':
      return null
  }
}

function NotDeclared() {
  return <span className="text-muted-foreground">Chưa khai báo</span>
}

/** Đang gửi thì icon của nút đổi thành vòng xoay. icon đã có aria-hidden như mọi icon trang trí khác. */
function BusyIcon({ busy, icon }: { busy: boolean; icon: ReactNode }) {
  return busy ? <Loader2 className="animate-spin" aria-hidden="true" /> : icon
}

// ---------- Thanh tiến trình và hộp "đã hủy" ----------

/**
 * Bốn bước Đã lên lịch → Đang diễn ra → Chờ xác nhận → Hoàn thành (TK 5.2). Danh sách có thứ tự (<ol>) để trình
 * đọc màn hình đọc "1 trên 4..."; bước hiện tại có aria-current="step".
 */
function SessionProgress({ status }: { status: SessionStatus }) {
  const current = progressIndex(status)
  if (current === null) {
    return null
  }
  const finished = status === 'COMPLETED'

  return (
    <ol aria-label="Tiến trình phiên" className="grid grid-cols-4">
      {PROGRESS_STEPS.map((step, index) => {
        const done = index < current || finished
        // Phiên đã hoàn thành thì cả 4 bước đều đã qua, không còn bước "hiện tại" để gắn aria-current.
        const isCurrent = index === current && !finished
        return (
          <li key={step} aria-current={isCurrent ? 'step' : undefined}
              className="relative flex flex-col items-center gap-1.5 px-1 text-center">
            {/* Đoạn nối từ bước trước tới bước này: tô màu khi đã tới bước này. */}
            {index > 0 && (
              <span aria-hidden="true"
                    className={cn('absolute top-4 right-1/2 h-0.5 w-full -translate-y-1/2',
                      index <= current ? 'bg-primary' : 'bg-border')} />
            )}
            <span className={cn(
              'relative flex size-8 items-center justify-center rounded-full border-2 text-xs font-medium tabular-nums',
              done && 'border-primary bg-primary text-primary-foreground',
              !done && isCurrent && 'border-primary bg-card text-primary',
              !done && !isCurrent && 'border-border bg-card text-muted-foreground',
            )}>
              {done ? <Check className="size-4" aria-hidden="true" /> : index + 1}
            </span>
            <span className={cn('text-xs', done || isCurrent ? 'font-medium' : 'text-muted-foreground')}>
              {SESSION_STATUS_LABELS[step]}
              {done && <span className="sr-only"> (đã qua)</span>}
            </span>
          </li>
        )
      })}
    </ol>
  )
}

/** Phiên đã hủy hiện riêng thay cho thanh tiến trình: ai hủy, lúc nào, lý do (D92: cancelledBy theo người xem). */
function CancelledBox({ session }: { session: SessionDetail }) {
  const by = session.cancelledBy === 'ME'
    ? 'Bạn'
    : session.cancelledBy === 'PARTNER'
      ? session.partner.fullName
      : session.cancelledBy === 'ADMIN' ? 'Quản trị viên' : null

  return (
    <div className="flex flex-col gap-1 rounded-lg bg-muted p-3 text-sm break-words">
      <p className="font-medium">Phiên đã hủy</p>
      {session.cancelledAt && (
        <p>{by ? `${by} đã hủy lúc` : 'Hủy lúc'} {formatDateTime(session.cancelledAt)}.</p>
      )}
      {session.cancelReason && <p><span className="font-medium">Lý do:</span> {session.cancelReason}</p>}
    </div>
  )
}

/**
 * Kết quả admin chốt báo cáo RESOLVED mới nhất (D107, D111). Admin chốt hủy thì ghi chú cũng là lý do hủy, nên hiện
 * ở cả hộp này và hộp "Phiên đã hủy" (TC440).
 */
function ResolutionBox({ resolution }: { resolution: SessionResolution }) {
  return (
    <div className="flex flex-col gap-1 rounded-lg bg-muted p-3 text-sm break-words">
      <p className="font-medium">Quản trị viên đã chốt phiên: {RESOLUTION_LABELS[resolution.result]}</p>
      {resolution.adminNote && (
        // pre-line: giữ xuống dòng admin đã gõ, vẫn tự ngắt dòng dài.
        <p className="whitespace-pre-line"><span className="font-medium">Ghi chú:</span> {resolution.adminNote}</p>
      )}
      <p>Lúc {formatDateTime(resolution.resolvedAt)}</p>
    </div>
  )
}

// ---------- Hộp thoại nhập lý do (hủy phiên, báo cáo sự cố) ----------

type ReasonDialogProps = {
  triggerIcon: ReactNode
  triggerLabel: string
  disabled: boolean
  title: string
  description: string
  submitLabel: string
  /** Hủy phiên là thao tác không quay lại được nên tô đỏ; gửi báo cáo thì không. */
  submitVariant: 'destructive' | 'default'
  successText: string
  /** Gửi lý do lên API; trả SessionDetail mới nếu API trả phiên (cancel), null nếu không (reports). */
  send: (reason: string) => Promise<SessionDetail | null>
  onFinished: OnFinished
}

function ReasonDialog({ triggerIcon, triggerLabel, disabled, onFinished, ...formProps }: ReasonDialogProps) {
  const [open, setOpen] = useState(false)
  return (
    <Dialog open={open} onOpenChange={setOpen}>
      <DialogTrigger asChild>
        <Button size="sm" variant="outline" disabled={disabled}>
          {triggerIcon}
          {triggerLabel}
        </Button>
      </DialogTrigger>
      {/* DialogContent chỉ được vẽ khi mở, nên mỗi lần mở là một form trống mới (như hộp thoại từ chối của S08). */}
      <DialogContent>
        <ReasonForm {...formProps} onFinished={(feedback, updated) => {
          setOpen(false)
          onFinished(feedback, updated)
        }} />
      </DialogContent>
    </Dialog>
  )
}

type ReasonFormProps = Omit<ReasonDialogProps, 'triggerIcon' | 'triggerLabel' | 'disabled'>

/**
 * Lý do bắt buộc (D88) nhưng do backend kiểm: gửi rỗng thì lỗi reason "Chưa nhập lý do" hiện dưới ô, hộp thoại vẫn
 * mở. Lỗi khác (409 bên kia vừa đổi trạng thái...) thì đóng hộp thoại và báo ở đầu trang như các nút khác.
 */
function ReasonForm({ title, description, submitLabel, submitVariant, successText, send, onFinished }: ReasonFormProps) {
  const [reason, setReason] = useState('')
  const [sending, setSending] = useState(false)
  const [reasonError, setReasonError] = useState<string | undefined>()

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setSending(true)
    setReasonError(undefined)
    try {
      const updated = await send(reason)
      onFinished({ kind: 'success', text: successText }, updated ?? undefined)
    } catch (e) {
      const error = toError(e)
      if (error.fieldErrors.reason) {
        setReasonError(error.fieldErrors.reason)
        setSending(false)
      } else {
        onFinished({ kind: 'error', text: error.message })
      }
    }
  }

  return (
    <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-4">
      <DialogHeader>
        <DialogTitle>{title}</DialogTitle>
        <DialogDescription>{description}</DialogDescription>
      </DialogHeader>
      <Field label="Lý do" error={reasonError} hint="Bắt buộc, tối đa 1000 ký tự">
        <Textarea rows={3} maxLength={1000} value={reason} onChange={(e) => setReason(e.target.value)} />
      </Field>
      <DialogFooter>
        <DialogClose asChild>
          <Button type="button" variant="outline" disabled={sending}>Quay lại</Button>
        </DialogClose>
        <Button type="submit" variant={submitVariant} disabled={sending}>
          {sending && <Loader2 className="animate-spin" aria-hidden="true" />}
          {submitLabel}
        </Button>
      </DialogFooter>
    </form>
  )
}

// ---------- Hộp thoại đánh giá (D111) ----------

type ReviewDialogProps = {
  sessionId: number
  partnerName: string
  disabled: boolean
  onFinished: OnFinished
}

/** Cùng cách với ReasonDialog: DialogContent chỉ vẽ khi mở, nên mỗi lần mở là một form trống mới. */
function ReviewDialog({ sessionId, partnerName, disabled, onFinished }: ReviewDialogProps) {
  const [open, setOpen] = useState(false)
  return (
    <Dialog open={open} onOpenChange={setOpen}>
      <DialogTrigger asChild>
        <Button size="sm" disabled={disabled}>
          <Star aria-hidden="true" />
          Đánh giá {partnerName}
        </Button>
      </DialogTrigger>
      <DialogContent>
        <ReviewForm sessionId={sessionId} partnerName={partnerName} onFinished={(feedback) => {
          setOpen(false)
          onFinished(feedback) // reviews trả đánh giá vừa tạo, không trả phiên: trang tải lại để thấy myReviewed mới
        }} />
      </DialogContent>
    </Dialog>
  )
}

type ReviewFormProps = Omit<ReviewDialogProps, 'disabled'>

/**
 * Số sao bắt buộc nhưng do backend kiểm (⚠3): gửi khi chưa chọn thì lỗi rating "Chưa chọn số sao" hiện dưới nhóm
 * sao, hộp thoại vẫn mở. Lỗi khác (409 đã đánh giá, phiên không còn hoàn thành...) thì đóng hộp thoại và báo ở đầu
 * trang, như ReasonForm.
 */
function ReviewForm({ sessionId, partnerName, onFinished }: ReviewFormProps) {
  const [rating, setRating] = useState<number | null>(null)
  const [comment, setComment] = useState('')
  const [sending, setSending] = useState(false)
  const [ratingError, setRatingError] = useState<string | undefined>()
  const [commentError, setCommentError] = useState<string | undefined>()

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setSending(true)
    setRatingError(undefined)
    setCommentError(undefined)
    try {
      const body: CreateReviewBody = { rating, comment }
      await apiRequest<ReviewResponse>(`/api/sessions/${sessionId}/reviews`, { method: 'POST', body })
      onFinished({ kind: 'success', text: 'Đã gửi đánh giá.' })
    } catch (e) {
      const error = toError(e)
      const { rating: ratingMessage, comment: commentMessage } = error.fieldErrors
      if (ratingMessage || commentMessage) {
        // Bean Validation trả mọi lỗi theo trường cùng lúc (D104): hiện đủ cả hai ô nếu có.
        setRatingError(ratingMessage)
        setCommentError(commentMessage)
        setSending(false)
      } else {
        onFinished({ kind: 'error', text: error.message })
      }
    }
  }

  return (
    <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-4">
      <DialogHeader>
        <DialogTitle>Đánh giá {partnerName}</DialogTitle>
        {/* R45, D115: đánh giá không sửa, không xóa được, nên nói trước khi gửi. */}
        <DialogDescription>
          Đánh giá hiện ở hồ sơ của {partnerName}. Gửi rồi thì không sửa, không xóa được.
        </DialogDescription>
      </DialogHeader>
      <RatingInput value={rating} onChange={setRating} error={ratingError} disabled={sending} />
      <Field label="Nhận xét" error={commentError} hint="Không bắt buộc, tối đa 1000 ký tự">
        <Textarea rows={4} maxLength={1000} value={comment} onChange={(e) => setComment(e.target.value)} />
      </Field>
      <DialogFooter>
        <DialogClose asChild>
          <Button type="button" variant="outline" disabled={sending}>Quay lại</Button>
        </DialogClose>
        <Button type="submit" disabled={sending}>
          {sending && <Loader2 className="animate-spin" aria-hidden="true" />}
          Gửi
        </Button>
      </DialogFooter>
    </form>
  )
}
