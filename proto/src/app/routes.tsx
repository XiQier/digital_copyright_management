import { createBrowserRouter, Navigate } from 'react-router';
import { Layout } from './components/layout/Layout';
import { LoginPage } from './pages/public/LoginPage';
import { RegisterPage } from './pages/public/RegisterPage';
import { WorksPage } from './pages/public/WorksPage';
import { WorkDetailPage } from './pages/public/WorkDetailPage';
import { PersonalCenterPage } from './pages/common/PersonalCenterPage';
import { SecurityPage } from './pages/common/SecurityPage';
import { MessagesPage } from './pages/common/MessagesPage';
import { CartPage } from './pages/buyer/CartPage';
import { OrdersPage } from './pages/buyer/OrdersPage';
import { OrderDetailPage } from './pages/buyer/OrderDetailPage';
import { LicensesPage } from './pages/buyer/LicensesPage';
import { ContractsPage } from './pages/buyer/ContractsPage';
import { ContractDetailPage } from './pages/buyer/ContractDetailPage';
import { ReportsPage } from './pages/buyer/ReportsPage';
import { NewReportPage } from './pages/buyer/NewReportPage';
import { ReportDetailPage } from './pages/buyer/ReportDetailPage';
import { AppealsPage } from './pages/buyer/AppealsPage';
import { EvidencePacksPage, EvidencePackDetailPage } from './pages/buyer/EvidencePacksPage';
import { MyWorksPage } from './pages/creator/MyWorksPage';
import { UploadWorkPage } from './pages/creator/UploadWorkPage';
import { WorkManagePage } from './pages/creator/WorkManagePage';
import { EvidencePage } from './pages/creator/EvidencePage';
import { OnChainPage } from './pages/creator/OnChainPage';
import { AdminUsersPage, AdminUserDetailPage } from './pages/admin/AdminUsersPage';
import { AdminWorksPage, AdminWorkDetailPage } from './pages/admin/AdminWorksPage';
import { SensitiveWordsPage } from './pages/admin/SensitiveWordsPage';
import { ViolationRulesPage } from './pages/admin/ViolationRulesPage';
import { AdminReportsPage, AdminReportDetailPage } from './pages/admin/AdminReportsPage';
import { AdminAppealsPage } from './pages/admin/AdminAppealsPage';
import { PunishmentsPage } from './pages/admin/PunishmentsPage';

export const router = createBrowserRouter([
  {
    path: '/login',
    element: <LoginPage />,
  },
  {
    path: '/register',
    element: <RegisterPage />,
  },
  {
    path: '/',
    element: <Layout />,
    children: [
      { index: true, element: <Navigate to="/works" replace /> },
      { path: 'works', element: <WorksPage /> },
      { path: 'works/:id', element: <WorkDetailPage /> },

      // Common
      { path: 'me', element: <PersonalCenterPage /> },
      { path: 'security', element: <SecurityPage /> },
      { path: 'messages', element: <MessagesPage /> },

      // Buyer
      { path: 'cart', element: <CartPage /> },
      { path: 'orders', element: <OrdersPage /> },
      { path: 'orders/:id', element: <OrderDetailPage /> },
      { path: 'licenses', element: <LicensesPage /> },
      { path: 'contracts', element: <ContractsPage /> },
      { path: 'contracts/:id', element: <ContractDetailPage /> },
      { path: 'reports', element: <ReportsPage /> },
      { path: 'reports/new', element: <NewReportPage /> },
      { path: 'reports/:id', element: <ReportDetailPage /> },
      { path: 'appeals', element: <AppealsPage /> },
      { path: 'evidence-packs', element: <EvidencePacksPage /> },
      { path: 'evidence-packs/:id', element: <EvidencePackDetailPage /> },

      // Creator
      { path: 'creator/works', element: <MyWorksPage /> },
      { path: 'creator/works/new', element: <UploadWorkPage /> },
      { path: 'creator/works/:id', element: <WorkManagePage /> },
      { path: 'creator/works/:id/evidence', element: <EvidencePage /> },
      { path: 'creator/onchain', element: <OnChainPage /> },

      // Admin
      { path: 'admin/users', element: <AdminUsersPage /> },
      { path: 'admin/users/:id', element: <AdminUserDetailPage /> },
      { path: 'admin/works', element: <AdminWorksPage /> },
      { path: 'admin/works/:id', element: <AdminWorkDetailPage /> },
      { path: 'admin/sensitive-words', element: <SensitiveWordsPage /> },
      { path: 'admin/violation-rules', element: <ViolationRulesPage /> },
      { path: 'admin/reports', element: <AdminReportsPage /> },
      { path: 'admin/reports/:id', element: <AdminReportDetailPage /> },
      { path: 'admin/appeals', element: <AdminAppealsPage /> },
      { path: 'admin/punishments', element: <PunishmentsPage /> },
    ],
  },
]);
