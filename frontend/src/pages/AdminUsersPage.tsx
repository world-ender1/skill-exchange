import { useEffect, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { Loader2, Lock, LockOpen, Search } from 'lucide-react'

import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent } from '@/components/ui/card'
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
import { Input } from '@/components/ui/input'
import { NativeSelect, NativeSelectOption } from '@/components/ui/native-select'
import { ApiError, apiRequest, toError } from '../api/client'
import type { AdminUserItem, UserStatus } from '../api/types'
import { ACCOUNT_STATUS_BADGE, ACCOUNT_STATUS_LABELS, accountAction, unlockTarget } from '../accountView'
import type { AccountAction } from '../accountView'
import { Field } from '../components/Field'
import { LoadError } from '../components/LoadError'
import { Notice } from '../components/Notice'
import { PageSkeleton } from '../components/PageSkeleton'
import type { Feedback } from '../components/ReasonDialog'
import { formatDate } from '../format'

/** "" = Tất cả: không gửi status (D110). */
type Filter = UserStatus | ''

/** Backend trả tối đa 50 dòng, không báo "còn nữa" (D110). */
const MAX_ROWS = 50

/** Thứ tự của ô lọc theo D112. */
const FILTER_OPTIONS: { value: Filter; label: string }[] = [
  { value: '', label: 'Tất cả' },
  { value: 'ACTIVE', label: ACCOUNT_STATUS_LABELS.ACTIVE },
  { value: 'PENDING_VERIFICATION', label: ACCOUNT_STATUS_LABELS.PENDING_VERIFICATION },
  { value: 'LOCKED', label: ACCOUNT_STATUS_LABELS.LOCKED },
]

/**
 * Điều kiện đã gửi lên API. round tăng mỗi lần bấm "Tìm" hay tải lại, để bấm "Tìm" với cùng điều kiện vẫn gọi
 * lại API (useEffect chạy lại khi object search đổi).
 */
type SearchState = { query: string; round: number }
/** Kết quả của một lần gọi, ghi kèm round đã gọi: round khác round hiện tại nghĩa là đang chờ lần gọi mới. */
type ResultState = { round: number; users?: AdminUserItem[]; error?: ApiError }

/** updated: tài khoản mới API trả (lock, unlock), có thì thay dòng; không có (lỗi) thì tải lại danh sách. */
type OnFinished = (feedback: Feedback, updated?: AdminUserItem) => void

/**
 * A03 – Quản lý tài khoản sinh viên (D109, D110, D112). Lọc, tìm, giới hạn 50 dòng đều ở backend; giao diện không
 * kiểm lặp quy tắc nào, chỉ hiện detail và lỗi theo ô mà backend trả.
 */
export function AdminUsersPage() {
  // Chữ đang gõ và trạng thái đang chọn: chỉ gửi khi bấm "Tìm".
  const [q, setQ] = useState('')
  const [status, setStatus] = useState<Filter>('')
  const [search, setSearch] = useState<SearchState>({ query: '', round: 0 })
  const [result, setResult] = useState<ResultState | null>(null)
  const [feedback, setFeedback] = useState<Feedback | null>(null)

  useEffect(() => {
    let cancelled = false
    apiRequest<AdminUserItem[]>(`/api/admin/users${search.query}`)
      .then((users) => {
        if (!cancelled) setResult({ round: search.round, users })
      })
      .catch((e: unknown) => {
        if (!cancelled) setResult({ round: search.round, error: toError(e) })
      })
    return () => {
      cancelled = true
    }
  }, [search])

  const loading = result === null || result.round !== search.round
  // Lỗi q chỉ của lần gọi mới nhất; đang gọi lại thì ẩn lỗi cũ.
  const qError = loading ? undefined : result.error?.fieldErrors.q

  function submit(event: FormEvent) {
    event.preventDefault()
    // URLSearchParams tự mã hóa ký tự đặc biệt như S10: "%" thành "%25", khoảng trắng thành "+".
    const params = new URLSearchParams()
    if (q !== '') params.set('q', q)
    if (status !== '') params.set('status', status)
    const text = params.toString()
    setFeedback(null)
    setSearch((s) => ({ query: text ? `?${text}` : '', round: s.round + 1 }))
  }

  /** Tải lại với điều kiện vừa gửi (không lấy chữ đang gõ dở trong ô). */
  function reload() {
    setSearch((s) => ({ query: s.query, round: s.round + 1 }))
  }

  const finish: OnFinished = (next, updated) => {
    setFeedback(next)
    if (updated) {
      // lock, unlock trả tài khoản mới (D109): thay đúng dòng đó, giữ chỗ trong danh sách kể cả khi không còn khớp
      // bộ lọc, để admin thấy kết quả vừa làm.
      setResult((r) => (r?.users
        ? { ...r, users: r.users.map((u) => (u.id === updated.id ? updated : u)) }
        : r))
    } else {
      reload() // 409 vì tab khác vừa đổi, 404...: tải lại để thấy trạng thái thật
    }
  }

  const users = result?.users
  let content: ReactNode
  if (users) {
    // Đang tải lại thì danh sách cũ vẫn hiện nhưng nút bị khóa (như S09, A02).
    content = <UserList users={users} locked={loading} onFinished={finish} />
  } else if (loading) {
    content = <PageSkeleton label="Đang tải tài khoản" />
  } else if (qError) {
    content = null // lỗi đã hiện dưới ô tìm
  } else {
    content = <LoadError message={result.error?.message ?? ''} onRetry={reload} />
  }

  return (
    <div className="flex flex-col gap-6">
      <h1>Tài khoản</h1>
      <Card>
        <CardContent>
          {/* Từ 640 px ba phần nằm trên một hàng như S10; hẹp hơn thì xếp dọc. */}
          <form onSubmit={submit} className="grid items-start gap-4 sm:grid-cols-[1fr_12rem_auto]">
            <Field label="Họ tên hoặc email" error={qError}>
              <Input type="search" value={q} onChange={(e) => setQ(e.target.value)} />
            </Field>
            <Field label="Trạng thái">
              <NativeSelect className="w-full" value={status} onChange={(e) => setStatus(e.target.value as Filter)}>
                {FILTER_OPTIONS.map((option) => (
                  <NativeSelectOption key={option.value} value={option.value}>{option.label}</NativeSelectOption>
                ))}
              </NativeSelect>
            </Field>
            {/* Nút thẳng hàng với ô nhập: chừa một dòng trống bằng chiều cao nhãn ở màn rộng. */}
            <Button type="submit" disabled={loading} className="sm:mt-7">
              {loading ? <Loader2 className="animate-spin" aria-hidden="true" /> : <Search aria-hidden="true" />}
              {loading ? 'Đang tìm…' : 'Tìm'}
            </Button>
          </form>
        </CardContent>
      </Card>

      {feedback && <Notice kind={feedback.kind}>{feedback.text}</Notice>}
      {content}
    </div>
  )
}

// ---------- Danh sách: bảng từ 640 px, thẻ dưới 640 px ----------

type UserListProps = {
  users: AdminUserItem[]
  /** Đang tải lại danh sách: khóa mọi nút. */
  locked: boolean
  onFinished: OnFinished
}

/**
 * Vẽ hai cách hiện như AvailabilityGrid (D84): bảng hiện từ 640 px, thẻ hiện dưới 640 px để màn 360 px không phải
 * cuộn ngang (TC444). Cách đang ẩn có display: none nên không nhận Tab, trình đọc màn hình không đọc.
 */
function UserList({ users, locked, onFinished }: UserListProps) {
  if (users.length === 0) {
    return <p className="text-muted-foreground">Không tìm thấy tài khoản nào.</p>
  }

  return (
    <div className="flex flex-col gap-4">
      <div className="hidden overflow-hidden rounded-xl border bg-card sm:block">
        <table className="w-full text-sm">
          <thead className="border-b bg-muted/50 text-left text-muted-foreground">
            <tr>
              {/* Họ tên và email chung một cột: bảng vẫn đọc được ở 768 px, khi thanh bên đã chiếm chỗ. */}
              <th scope="col" className="px-4 py-3 font-medium">Tài khoản</th>
              <th scope="col" className="px-4 py-3 font-medium">Trạng thái</th>
              <th scope="col" className="px-4 py-3 font-medium">Ngày tạo</th>
              <th scope="col" className="px-4 py-3"><span className="sr-only">Thao tác</span></th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {users.map((user) => (
              <tr key={user.id}>
                <td className="px-4 py-3">
                  <div className="font-medium break-words">{user.fullName}</div>
                  {/* break-all: email là một chuỗi dài không có dấu cách, phải cho ngắt giữa chữ. */}
                  <div className="break-all text-muted-foreground">{user.email}</div>
                </td>
                <td className="px-4 py-3"><StatusBadge status={user.status} /></td>
                <td className="px-4 py-3 whitespace-nowrap tabular-nums"><CreatedDate iso={user.createdAt} /></td>
                <td className="px-4 py-3 text-right">
                  <AccountActionDialog user={user} disabled={locked} onFinished={onFinished} />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <ul className="flex flex-col gap-3 sm:hidden">
        {users.map((user) => (
          // min-w-0: tên hay email rất dài không đẩy trang 360 px rộng ra (như S10).
          <li key={user.id} className="min-w-0">
            <Card>
              <CardContent className="flex flex-col gap-3">
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <div className="flex min-w-0 flex-col">
                    <h2 className="text-base break-words">{user.fullName}</h2>
                    <span className="text-sm break-all text-muted-foreground">{user.email}</span>
                  </div>
                  <StatusBadge status={user.status} />
                </div>
                <p className="text-sm text-muted-foreground">Tạo ngày <CreatedDate iso={user.createdAt} /></p>
                <div>
                  <AccountActionDialog user={user} disabled={locked} onFinished={onFinished} />
                </div>
              </CardContent>
            </Card>
          </li>
        ))}
      </ul>

      {users.length === MAX_ROWS && (
        <p className="text-sm text-muted-foreground">Chỉ hiện 50 tài khoản mới nhất, hãy tìm để thu hẹp.</p>
      )}
    </div>
  )
}

function StatusBadge({ status }: { status: UserStatus }) {
  return <Badge variant={ACCOUNT_STATUS_BADGE[status]}>{ACCOUNT_STATUS_LABELS[status]}</Badge>
}

function CreatedDate({ iso }: { iso: string }) {
  return <time dateTime={iso}>{formatDate(iso)}</time>
}

// ---------- Khóa / mở khóa có hỏi xác nhận ----------

type AccountActionDialogProps = {
  user: AdminUserItem
  disabled: boolean
  onFinished: OnFinished
}

const ACTION_LABELS: Record<AccountAction, string> = { lock: 'Khóa', unlock: 'Mở khóa' }

/**
 * Nút "Khóa"/"Mở khóa" và hộp thoại xác nhận của nó (D112: cả hai đều hỏi, vì khóa có hiệu lực ngay). Cùng cách với
 * ReasonDialog: có DialogTrigger nên đóng hộp thoại thì tiêu điểm về lại nút; nội dung chỉ được vẽ khi mở.
 */
function AccountActionDialog({ user, disabled, onFinished }: AccountActionDialogProps) {
  const [open, setOpen] = useState(false)
  const action = accountAction(user.status)
  const Icon = action === 'lock' ? Lock : LockOpen

  return (
    <Dialog open={open} onOpenChange={setOpen}>
      <DialogTrigger asChild>
        {/* aria-label có tên người: 50 nút "Khóa" giống hệt nhau thì trình đọc màn hình không phân biệt được. */}
        <Button size="sm" variant={action === 'lock' ? 'destructive' : 'outline'} disabled={disabled}
                aria-label={`${ACTION_LABELS[action]} ${user.fullName}`}>
          <Icon aria-hidden="true" />
          {ACTION_LABELS[action]}
        </Button>
      </DialogTrigger>
      <DialogContent>
        <ConfirmBody user={user} action={action} onFinished={(feedback, updated) => {
          setOpen(false)
          onFinished(feedback, updated)
        }} />
      </DialogContent>
    </Dialog>
  )
}

type ConfirmBodyProps = {
  user: AdminUserItem
  action: AccountAction
  onFinished: OnFinished
}

function ConfirmBody(props: ConfirmBodyProps) {
  // Giữ bản lúc mở hộp thoại: khóa xong thì trang thay dòng ngay, mà hộp thoại còn mờ dần vài trăm mili giây;
  // đọc props lúc đó thì tiêu đề nhảy sang "Mở khóa tài khoản…" trước khi biến mất.
  const [{ user, action }] = useState(props)
  const { onFinished } = props
  const [sending, setSending] = useState(false)

  async function confirm() {
    setSending(true)
    try {
      // Không có body: trạng thái mới do backend quyết, kể cả trạng thái sau mở khóa (D109, R06).
      const updated = await apiRequest<AdminUserItem>(`/api/admin/users/${user.id}/${action}`, { method: 'POST' })
      const text = action === 'lock'
        ? `Đã khóa tài khoản ${updated.fullName}.`
        : `Đã mở khóa tài khoản ${updated.fullName}, trạng thái: ${ACCOUNT_STATUS_LABELS[updated.status]}.`
      onFinished({ kind: 'success', text }, updated)
    } catch (e) {
      onFinished({ kind: 'error', text: toError(e).message })
    }
  }

  return (
    <div className="flex flex-col gap-4">
      <DialogHeader>
        <DialogTitle className="break-words">
          {action === 'lock' ? 'Khóa' : 'Mở khóa'} tài khoản {user.fullName}?
        </DialogTitle>
        {/* Email ngay dưới tên: hai sinh viên có thể trùng họ tên. */}
        <p className="text-sm break-all text-muted-foreground">{user.email}</p>
        <DialogDescription>{consequence(user, action)}</DialogDescription>
      </DialogHeader>
      <DialogFooter>
        <DialogClose asChild>
          <Button type="button" variant="outline" disabled={sending}>Quay lại</Button>
        </DialogClose>
        <Button type="button" variant={action === 'lock' ? 'destructive' : 'default'} disabled={sending}
                onClick={confirm}>
          {sending && <Loader2 className="animate-spin" aria-hidden="true" />}
          {action === 'lock' ? 'Khóa tài khoản' : 'Mở khóa'}
        </Button>
      </DialogFooter>
    </div>
  )
}

/** Hệ quả ghi trong hộp thoại (D109, D115; R06 cho trạng thái sau mở khóa). */
function consequence(user: AdminUserItem, action: AccountAction): string {
  const name = user.fullName
  if (action === 'lock') {
    return `Có hiệu lực ngay: ${name} bị từ chối ở thao tác kế tiếp, không đăng nhập lại được, không còn hiện trong `
      + 'gợi ý và tìm kiếm. Yêu cầu, phiên đang dở và đánh giá đã viết giữ nguyên. Hệ thống không gửi thư báo.'
  }
  return unlockTarget(user) === 'ACTIVE'
    ? `Tài khoản về Đang hoạt động: ${name} dùng lại được ngay và lại hiện trong gợi ý, tìm kiếm.`
    : `Tài khoản về Chưa xác thực vì ${name} chưa xác thực email: phải xác thực email rồi mới dùng được. `
      + 'Hệ thống không tự gửi lại thư xác thực.'
}
