import { cloneElement, isValidElement, useId } from 'react'
import type { ReactNode } from 'react'

import {
  Field as FieldRoot,
  FieldDescription,
  FieldError,
  FieldLabel,
} from '@/components/ui/field'

type FieldProps = {
  label: string
  /** Lỗi của ô này lấy từ errors[] của backend (D24); không có thì không hiện gì. */
  error?: string
  /** Gợi ý dưới ô; có thể chứa link (ví dụ S07 trỏ tới trang Kỹ năng). */
  hint?: ReactNode
  /** Lớp thêm cho khung ngoài, ví dụ "sm:col-span-2" để ô chiếm hai cột của lưới form. */
  className?: string
  /** Đúng một ô nhập (input, select, textarea...). */
  children: ReactNode
}

/** Thuộc tính Field gắn thêm vào ô nhập con. */
type ControlProps = {
  id?: string
  'aria-invalid'?: boolean
  'aria-describedby'?: string
}

/**
 * Một ô nhập có nhãn, gợi ý và lỗi ngay bên dưới (D85: tham số giữ như cũ, bên trong dùng Field của shadcn/ui).
 *
 * Bản cũ bọc ô nhập trong <label> nên nhãn tự nối với ô. Field của shadcn/ui đặt nhãn cạnh ô, nên phải nối
 * bằng id: useId() sinh id, cloneElement gắn id đó (và aria-invalid, aria-describedby để trình đọc màn hình
 * đọc lỗi khi vào ô) vào ô nhập con. Nhờ vậy các trang vẫn viết <Field label="..."><input .../></Field> như cũ.
 *
 * Gợi ý vẫn hiện khi ô có lỗi (D113): gợi ý có thể là thông tin cần lúc sửa lỗi (link tới trang Kỹ năng ở S07,
 * "Người nhận chỉ thấy sau khi chấp nhận"). Gợi ý đứng trên, lỗi đứng dưới, nên gợi ý không nhảy chỗ khi lỗi hiện ra.
 */
export function Field({ label, error, hint, className, children }: FieldProps) {
  const generatedId = useId()
  const hintId = `${generatedId}-hint`
  const errorId = `${generatedId}-error`
  // aria-describedby nhận nhiều id cách nhau bằng dấu cách: trình đọc màn hình đọc gợi ý rồi tới lỗi.
  const describedBy = [hint ? hintId : null, error ? errorId : null].filter(Boolean).join(' ') || undefined

  let controlId = generatedId
  let control = children
  if (isValidElement<ControlProps>(children)) {
    controlId = children.props.id ?? generatedId
    control = cloneElement(children, {
      id: controlId,
      'aria-invalid': error ? true : undefined,
      'aria-describedby': describedBy,
    })
  }

  return (
    <FieldRoot data-invalid={error ? true : undefined} className={className}>
      <FieldLabel htmlFor={controlId}>{label}</FieldLabel>
      {control}
      {hint && <FieldDescription id={hintId}>{hint}</FieldDescription>}
      {error && <FieldError id={errorId}>{error}</FieldError>}
    </FieldRoot>
  )
}
