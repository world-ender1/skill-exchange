import { BrowserRouter, Navigate, Route, Routes, useOutletContext } from 'react-router'

import type { Role } from './api/types'
import { RequireAdmin } from './auth/RequireAdmin'
import { RequireAuth } from './auth/RequireAuth'
import { RequireStudent } from './auth/RequireStudent'
import { Layout } from './components/Layout'
import { AdminReportDetailPage } from './pages/AdminReportDetailPage'
import { AdminReportsPage } from './pages/AdminReportsPage'
import { AdminSkillsPage } from './pages/AdminSkillsPage'
import { AdminUsersPage } from './pages/AdminUsersPage'
import { LoginPage } from './pages/LoginPage'
import { MatchesPage } from './pages/MatchesPage'
import { ProfilePage } from './pages/ProfilePage'
import { RequestsPage } from './pages/RequestsPage'
import { SearchPage } from './pages/SearchPage'
import { SendRequestPage } from './pages/SendRequestPage'
import { SessionDetailPage } from './pages/SessionDetailPage'
import { SessionsPage } from './pages/SessionsPage'
import { SkillsPage } from './pages/SkillsPage'
import { UserProfilePage } from './pages/UserProfilePage'
import { VerifyEmailPage } from './pages/VerifyEmailPage'

/**
 * Bản đồ đường dẫn → màn hình (kế hoạch tuần 3 bước 10, tuần 4 bước 10, tuần 5 bước 10, tuần 6 bước 9–11,
 * tuần 7 bước 9–10).
 */
export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        {/* D5: link trong thư trỏ tới ${FRONTEND_URL}/verify-email?token=...; trang công khai. */}
        <Route path="/verify-email" element={<VerifyEmailPage />} />

        {/* Các trang cần đăng nhập: RequireAuth kiểm vé, Layout đọc vai trò từ /api/me và vẽ menu. */}
        <Route element={<RequireAuth />}>
          <Route element={<Layout />}>
            <Route element={<RequireStudent />}>
              <Route path="/profile" element={<ProfilePage />} />
              <Route path="/skills" element={<SkillsPage />} />
              <Route path="/matches" element={<MatchesPage />} />
              <Route path="/users/:id" element={<UserProfilePage />} />
              {/* S07 (D95): trang riêng, mở từ nút "Gửi yêu cầu" ở S05, S06; ?type=TWO_WAY chọn sẵn loại. */}
              <Route path="/users/:id/request" element={<SendRequestPage />} />
              <Route path="/search" element={<SearchPage />} />
              {/* S08 (D95, Q10): hai tab theo ?box=received|sent; không có trang chi tiết yêu cầu riêng. */}
              <Route path="/requests" element={<RequestsPage />} />
              {/* S09 (D95, Q10): danh sách phiên và chi tiết một phiên (mở từ "Xem phiên" của S08). */}
              <Route path="/sessions" element={<SessionsPage />} />
              <Route path="/sessions/:id" element={<SessionDetailPage />} />
            </Route>

            <Route element={<RequireAdmin />}>
              <Route path="/admin/skills" element={<AdminSkillsPage />} />
              {/* A02 (D112): hàng đợi và trang chi tiết riêng, vì chi tiết không vừa hộp thoại ở 360 px. */}
              <Route path="/admin/reports" element={<AdminReportsPage />} />
              <Route path="/admin/reports/:id" element={<AdminReportDetailPage />} />
              {/* A03 (D112): khóa/mở khóa ngay trên danh sách, có hỏi xác nhận. */}
              <Route path="/admin/users" element={<AdminUsersPage />} />
            </Route>

            {/* "/", đường dẫn lạ (kể cả /admin/<chưa có>) và ngay sau đăng nhập: về trang chính theo vai trò. */}
            <Route path="*" element={<RoleHome />} />
          </Route>
        </Route>
      </Routes>
    </BrowserRouter>
  )
}

/**
 * Trang chính theo vai trò (D76): ADMIN vào A01, STUDENT vào S03.
 * Nằm trong Layout nên vai trò đã được đọc từ /api/me; chưa đăng nhập thì RequireAuth đã chuyển về /login.
 */
function RoleHome() {
  const role = useOutletContext<Role>()
  return <Navigate to={role === 'ADMIN' ? '/admin/skills' : '/profile'} replace />
}
