import { useId } from 'react'
import { Star } from 'lucide-react'
import { RadioGroup as RadioGroupPrimitive } from 'radix-ui'

import { FieldError, FieldLegend, FieldSet } from '@/components/ui/field'
import { RadioGroup } from '@/components/ui/radio-group'
import { cn } from '@/lib/utils'

const STARS = [1, 2, 3, 4, 5]

// Vùng bấm 40 px (icon 28 px + đệm), vòng focus như Button của shadcn/ui.
const STAR_BUTTON_CLASS = 'rounded-md p-1.5 outline-none hover:bg-muted focus-visible:ring-3 '
  + 'focus-visible:ring-ring/50 disabled:cursor-not-allowed disabled:opacity-50'

type RatingInputProps = {
  /** Số sao đang chọn; null = chưa chọn. */
  value: number | null
  onChange: (value: number) => void
  /** Lỗi rating từ errors[] của backend (D24), hiện ngay dưới nhóm sao. */
  error?: string
  disabled?: boolean
}

/**
 * Chọn 1–5 sao cho hộp thoại đánh giá ở S09 (D111).
 *
 * Bên dưới là một nhóm radio: chọn đúng một trong năm giá trị. Phần bàn phím do Radix lo: Tab vào nhóm (tới sao đang
 * chọn, chưa chọn thì sao đầu), phím mũi tên đổi sao, Space chọn sao đang đứng. Mỗi sao tự vẽ bằng Item của
 * radix-ui, vì RadioGroupItem của shadcn/ui luôn vẽ vòng tròn và bỏ qua children.
 *
 * Bao bằng fieldset + legend như hai nhóm radio của S07; legend cũng là tên trợ năng của nhóm (aria-labelledby).
 */
export function RatingInput({ value, onChange, error, disabled }: RatingInputProps) {
  const ids = useId()
  const legendId = `${ids}-legend`
  const errorId = `${ids}-error`

  return (
    <FieldSet className="gap-2" data-invalid={error ? true : undefined}>
      <FieldLegend id={legendId} variant="label">Số sao</FieldLegend>
      <div className="flex flex-wrap items-center gap-3">
        {/* Radix giữ giá trị dạng chuỗi; '' (không trùng sao nào) = chưa chọn mà vẫn là ô có điều khiển. */}
        <RadioGroup value={value === null ? '' : String(value)} onValueChange={(next) => onChange(Number(next))}
                    disabled={disabled} aria-labelledby={legendId}
                    aria-invalid={error ? true : undefined} aria-describedby={error ? errorId : undefined}
                    className="flex w-auto gap-1">
          {STARS.map((star) => {
            // Tô từ sao 1 tới sao đã chọn, như cách đọc "4 sao" quen thuộc; màu warning như S05 (D111).
            const filled = value !== null && star <= value
            return (
              <RadioGroupPrimitive.Item key={star} value={String(star)} aria-label={`${star} sao`}
                                        className={STAR_BUTTON_CLASS}>
                <Star aria-hidden="true"
                      className={cn('size-7', filled ? 'fill-current text-warning' : 'text-muted-foreground')} />
              </RadioGroupPrimitive.Item>
            )
          })}
        </RadioGroup>
        {/* Trình đọc màn hình đã đọc "4 sao, đã chọn" từ chính nút radio nên chữ này chỉ để mắt nhìn. */}
        <span className="text-sm text-muted-foreground tabular-nums" aria-hidden="true">
          {value === null ? 'Chưa chọn' : `${value}/5`}
        </span>
      </div>
      {error && <FieldError id={errorId}>{error}</FieldError>}
    </FieldSet>
  )
}
