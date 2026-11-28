import { useEffect, useState } from 'react'
import { MonitorSmartphone, Send, Star } from 'lucide-react'
import { Link, useParams } from 'react-router'

import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { cn } from '@/lib/utils'
import { apiRequest, toError } from '../api/client'
import type { MyProfile, PublicProfile, UserReviewItem, UserReviewsResponse } from '../api/types'
import { slotKey } from '../availability'
import { AvailabilityGrid } from '../components/AvailabilityGrid'
import { LoadError } from '../components/LoadError'
import { PageSkeleton } from '../components/PageSkeleton'
import { UserAvatar } from '../components/UserAvatar'
import { formatDate, formatLevel, formatMode } from '../format'

/**
 * S06 – Hồ sơ người khác (TK 4.3, 6.1). Chỉ thông tin công khai: API không trả email, số điện thoại,
 * liên hệ (NFR-02), nên trang này không có gì riêng tư để "lỡ" hiện ra.
 * Nút "Gửi yêu cầu" ở thẻ đầu trang mở S07 (D95, tuần 6 bước 9). Điểm trung bình và danh sách đánh giá nhận được
 * lấy từ GET /api/users/{id}/reviews (D105, D111): hồ sơ công khai không chứa điểm (Q4).
 */
export function UserProfilePage() {
  // useParams: đọc phần ":id" của đường dẫn /users/:id.
  const { id } = useParams()
  const [result, setResult] = useState<
    { id: string; profile?: PublicProfile; reviews?: UserReviewsResponse; myId?: number; error?: string } | null
  >(null)
  // Tăng để tải lại sau lỗi (nút "Thử lại", kế hoạch tuần 6 bước 1).
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let cancelled = false
    // encodeURIComponent: id lấy từ URL người dùng gõ được, không ghép thô vào đường dẫn API.
    const userPath = `/api/users/${encodeURIComponent(id ?? '')}`
    // Ba API gọi song song, chờ đủ cả ba mới vẽ trang (D111):
    // - /reviews: điểm trung bình và danh sách đánh giá (D105);
    // - /api/me: biết đây có phải hồ sơ của chính mình (ẩn nút "Gửi yêu cầu", D95), vì trang trong
    //   RequireStudent không nhận được thông tin người dùng từ Layout.
    Promise.all([
      apiRequest<PublicProfile>(userPath),
      apiRequest<UserReviewsResponse>(`${userPath}/reviews`),
      apiRequest<MyProfile>('/api/me'),
    ])
      .then(([profile, reviews, me]) => {
        if (!cancelled) setResult({ id: id ?? '', profile, reviews, myId: me.id })
      })
      .catch((e: unknown) => {
        // Promise.all dừng ở lỗi đến trước. 404 (không có, bị khóa, admin...) và 400 (/users/abc) thì hồ sơ và
        // đánh giá cùng trả một câu (D105), nên lỗi nào đến trước cũng hiện cùng detail của backend.
        if (!cancelled) setResult({ id: id ?? '', error: toError(e).message })
      })
    return () => {
      cancelled = true
    }
  }, [id, reloadKey])

  // Khi đổi sang hồ sơ khác, kết quả cũ (id khác) coi như chưa tải.
  if (!result || result.id !== (id ?? '')) {
    return <PageSkeleton label="Đang tải hồ sơ" />
  }
  if (result.error || !result.profile || !result.reviews) {
    return <LoadError message={result.error ?? ''} onRetry={() => { setResult(null); setReloadKey((k) => k + 1) }} />
  }

  const profile = result.profile
  const reviews = result.reviews
  const slots = new Set(profile.availability.map((s) => slotKey(s.dayOfWeek, s.period)))

  return (
    <div className="flex flex-col gap-6">
      <Card>
        <CardContent className="flex flex-col gap-4">
          <div className="flex flex-wrap items-center gap-4">
            <UserAvatar fullName={profile.fullName} className="size-14 text-lg" />
            <div className="flex min-w-0 flex-1 flex-col gap-1">
              <h1 className="break-words">{profile.fullName}</h1>
              <RatingSummary ratingAverage={reviews.ratingAverage} reviewCount={reviews.reviewCount} />
              <span className="flex items-center gap-1.5 text-sm text-muted-foreground">
                <MonitorSmartphone className="size-4" aria-hidden="true" />
                Hình thức học: {formatMode(profile.learningMode)}
              </span>
            </div>
            {/* D95: luôn hiện, trừ hồ sơ của chính mình. Đã có yêu cầu đang chờ thì S07 hiện lỗi 409 khi gửi.
                Không truyền ?type: mở từ S06 thì loại mặc định là ONE_WAY. */}
            {profile.id !== result.myId && (
              <Button asChild>
                <Link to={`/users/${profile.id}/request`}>
                  <Send aria-hidden="true" />
                  Gửi yêu cầu
                </Link>
              </Button>
            )}
          </div>
          {profile.bio
            ? <p className="break-words whitespace-pre-line">{profile.bio}</p>
            : <p className="text-muted-foreground">Chưa có giới thiệu.</p>}
        </CardContent>
      </Card>

      <div className="grid items-start gap-6 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle className="text-lg"><h2 className="text-lg">Có thể dạy</h2></CardTitle>
            <CardDescription>Trình độ do người dùng tự khai báo.</CardDescription>
          </CardHeader>
          <CardContent>
            {profile.teachSkills.length === 0
              ? <p className="text-muted-foreground">Chưa khai báo.</p>
              : (
                <ul className="flex flex-col divide-y">
                  {profile.teachSkills.map((skill) => (
                    <SkillLine key={skill.skillId} name={skill.skillName} category={skill.categoryName}
                               badge={formatLevel(skill.level)} />
                  ))}
                </ul>
              )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="text-lg"><h2 className="text-lg">Muốn học</h2></CardTitle>
          </CardHeader>
          <CardContent>
            {profile.learnSkills.length === 0
              ? <p className="text-muted-foreground">Chưa khai báo.</p>
              : (
                <ul className="flex flex-col divide-y">
                  {profile.learnSkills.map((skill) => (
                    <SkillLine key={skill.skillId} name={skill.skillName} category={skill.categoryName}
                               badge={skill.targetLevel === null
                                 ? 'chưa đặt mục tiêu'
                                 : `mục tiêu ${formatLevel(skill.targetLevel)}`} />
                  ))}
                </ul>
              )}
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardHeader>
          <CardTitle className="text-lg"><h2 className="text-lg">Lịch rảnh</h2></CardTitle>
        </CardHeader>
        <CardContent>
          {profile.availability.length === 0
            ? <p className="text-muted-foreground">Chưa khai báo.</p>
            // D84: cùng lưới với S03, ở chế độ chỉ đọc (không truyền onToggle).
            : <AvailabilityGrid selected={slots} />}
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle className="text-lg"><h2 className="text-lg">Đánh giá nhận được</h2></CardTitle>
          <CardDescription>Do người cùng tham gia phiên viết sau khi phiên hoàn thành.</CardDescription>
        </CardHeader>
        <CardContent>
          {reviews.reviews.length === 0
            ? <p className="text-muted-foreground">Chưa có đánh giá.</p>
            : (
              // Giữ đúng thứ tự API (mới nhất lên đầu, D105), không sắp xếp lại ở giao diện.
              <ul className="flex flex-col divide-y">
                {reviews.reviews.map((review) => <ReviewLine key={review.id} review={review} />)}
              </ul>
            )}
        </CardContent>
      </Card>
    </div>
  )
}

/**
 * "★ 4.333 · 3 đánh giá" ở đầu trang (D111). Số in nguyên giá trị API như S05 (D50, NFR-09): không toFixed, không
 * làm tròn lại. Icon và dấu "·" chỉ để mắt nhìn; chữ ẩn " sao trung bình," giúp trình đọc màn hình đọc thành câu.
 */
function RatingSummary({ ratingAverage, reviewCount }: { ratingAverage: number | null; reviewCount: number }) {
  // API trả ratingAverage null đúng khi chưa có đánh giá nào (D105); 0 sao không phải "chưa có".
  if (ratingAverage === null) {
    return <span className="text-sm text-muted-foreground">Chưa có đánh giá</span>
  }
  return (
    <span className="flex flex-wrap items-center gap-1.5 text-sm">
      <Star className="size-4 fill-current text-warning" aria-hidden="true" />
      <span className="font-medium tabular-nums">
        {ratingAverage}<span className="sr-only"> sao trung bình,</span>
      </span>
      <span aria-hidden="true">·</span>
      <span>{reviewCount} đánh giá</span>
    </span>
  )
}

const STARS = [1, 2, 3, 4, 5]

function ReviewLine({ review }: { review: UserReviewItem }) {
  return (
    <li className="flex flex-col gap-1.5 py-3 first:pt-0 last:pb-0">
      <div className="flex flex-wrap items-baseline justify-between gap-x-3 gap-y-1">
        {/* Không link tới hồ sơ người viết (Q8): người đó có thể đã bị khóa, link sẽ ra trang 404. */}
        <span className="font-medium break-words">{review.reviewer.fullName}</span>
        <time dateTime={review.createdAt} className="text-sm text-muted-foreground">
          {formatDate(review.createdAt)}
        </time>
      </div>
      {/* role="img" gom năm icon thành một hình có tên "4 sao", thay vì để trình đọc màn hình bỏ qua cả năm icon. */}
      <span role="img" aria-label={`${review.rating} sao`} className="flex gap-0.5">
        {STARS.map((star) => (
          <Star key={star} aria-hidden="true"
                className={cn('size-4', star <= review.rating ? 'fill-current text-warning' : 'text-muted-foreground')} />
        ))}
      </span>
      {review.comment && <p className="break-words whitespace-pre-line">{review.comment}</p>}
    </li>
  )
}

function SkillLine({ name, category, badge }: { name: string; category: string; badge: string }) {
  return (
    <li className="flex flex-wrap items-center justify-between gap-2 py-2 first:pt-0 last:pb-0">
      <span>
        <span className="font-medium">{name}</span> <span className="text-sm text-muted-foreground">({category})</span>
      </span>
      <Badge variant="secondary">{badge}</Badge>
    </li>
  )
}
