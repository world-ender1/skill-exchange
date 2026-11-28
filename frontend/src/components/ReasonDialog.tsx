import { useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { Loader2 } from 'lucide-react'

import { Button } from '@/components/ui/button'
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
import { Textarea } from '@/components/ui/textarea'
import { toError } from '../api/client'
import { Field } from './Field'

/** Kết quả của một lần bấm nút, trang hiện ở đầu trang bằng Notice. */
export type Feedback = { kind: 'success' | 'error'; text: string }

type ReasonDialogProps<T> = {
  triggerIcon: ReactNode
  triggerLabel: string
  disabled: boolean
  title: string
  /** Hệ quả của thao tác, đọc trước khi gửi (hủy có tính vào tỉ lệ hoàn thành không, ai thấy ghi chú...). */
  description: string
  /** Nhãn của ô chữ: "Lý do" (S09), "Ghi chú" (A02). */
  fieldLabel: string
  /** Tên trường trong errors[] của backend ứng với ô chữ: reason (D88), note (D107). */
  fieldName: string
  submitLabel: string
  /** Thao tác không quay lại được (hủy phiên, chốt hủy) thì tô đỏ. */
  submitVariant: 'destructive' | 'default'
  successText: string
  /** Gửi chữ lên API; trả dữ liệu mới nếu API trả (cancel, resolve), null nếu không (reports). */
  send: (text: string) => Promise<T | null>
  /** updated: dữ liệu mới API trả, có thì trang vẽ luôn; không có (lỗi, hoặc API không trả) thì trang tải lại. */
  onFinished: (feedback: Feedback, updated?: T) => void
}

/**
 * Nút mở hộp thoại nhập một đoạn chữ bắt buộc rồi gửi: hủy phiên, báo cáo sự cố (S09), admin chốt phiên (A02).
 * T là kiểu dữ liệu API trả về (SessionDetail ở S09, AdminReportDetail ở A02): tham số kiểu (generic) như List<T>
 * của Java, để một component dùng được cho nhiều API mà TypeScript vẫn kiểm đúng kiểu ở từng trang.
 */
export function ReasonDialog<T>({ triggerIcon, triggerLabel, disabled, onFinished, ...formProps }: ReasonDialogProps<T>) {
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
        <ReasonForm<T> {...formProps} onFinished={(feedback, updated) => {
          setOpen(false)
          onFinished(feedback, updated)
        }} />
      </DialogContent>
    </Dialog>
  )
}

type ReasonFormProps<T> = Omit<ReasonDialogProps<T>, 'triggerIcon' | 'triggerLabel' | 'disabled'>

/**
 * Chữ bắt buộc (D88, D107) nhưng do backend kiểm: gửi rỗng thì lỗi theo trường ("Chưa nhập lý do", "Chưa nhập ghi
 * chú") hiện dưới ô, hộp thoại vẫn mở. Lỗi khác (409 bên kia hoặc tab khác vừa đổi trạng thái...) thì đóng hộp thoại
 * và báo ở đầu trang như các nút khác.
 */
function ReasonForm<T>({ title, description, fieldLabel, fieldName, submitLabel, submitVariant, successText, send,
                         onFinished }: ReasonFormProps<T>) {
  const [text, setText] = useState('')
  const [sending, setSending] = useState(false)
  const [fieldError, setFieldError] = useState<string | undefined>()

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setSending(true)
    setFieldError(undefined)
    try {
      const updated = await send(text)
      onFinished({ kind: 'success', text: successText }, updated ?? undefined)
    } catch (e) {
      const error = toError(e)
      if (error.fieldErrors[fieldName]) {
        setFieldError(error.fieldErrors[fieldName])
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
      <Field label={fieldLabel} error={fieldError} hint="Bắt buộc, tối đa 1000 ký tự">
        <Textarea rows={3} maxLength={1000} value={text} onChange={(e) => setText(e.target.value)} />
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
