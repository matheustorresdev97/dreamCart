import { QueryClientProvider } from '@tanstack/react-query'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { RequireAuth } from '@/app/RequireAuth'
import { AppLayout } from '@/app/layout/AppLayout'
import { UiProvider } from '@/app/ui-context'
import { AdminCategoriesPage } from '@/features/admin/pages/AdminCategoriesPage'
import { AdminDashboardPage } from '@/features/admin/pages/AdminDashboardPage'
import { AdminLayout } from '@/features/admin/pages/AdminLayout'
import { AdminOrdersPage } from '@/features/admin/pages/AdminOrdersPage'
import { AdminProductsPage } from '@/features/admin/pages/AdminProductsPage'
import { AdminUsersPage } from '@/features/admin/pages/AdminUsersPage'
import { AuthProvider } from '@/features/auth/context'
import { CartPage } from '@/features/cart/pages/CartPage'
import { CatalogPage } from '@/features/products/pages/CatalogPage'
import { ProductDetailPage } from '@/features/products/pages/ProductDetailPage'
import { ProfilePage } from '@/features/users/pages/ProfilePage'
import { queryClient } from '@/lib/query-client'

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <UiProvider>
          <BrowserRouter>
            <Routes>
              <Route element={<AppLayout />}>
                <Route index element={<CatalogPage />} />
                <Route path="produtos/:id" element={<ProductDetailPage />} />
                <Route
                  path="carrinho"
                  element={
                    <RequireAuth>
                      <CartPage />
                    </RequireAuth>
                  }
                />
                <Route
                  path="perfil"
                  element={
                    <RequireAuth>
                      <ProfilePage />
                    </RequireAuth>
                  }
                />
                <Route
                  path="admin"
                  element={
                    <RequireAuth adminOnly>
                      <AdminLayout />
                    </RequireAuth>
                  }
                >
                  <Route index element={<AdminDashboardPage />} />
                  <Route path="produtos" element={<AdminProductsPage />} />
                  <Route path="categorias" element={<AdminCategoriesPage />} />
                  <Route path="pedidos" element={<AdminOrdersPage />} />
                  <Route path="usuarios" element={<AdminUsersPage />} />
                </Route>
              </Route>
            </Routes>
          </BrowserRouter>
        </UiProvider>
      </AuthProvider>
    </QueryClientProvider>
  )
}

export default App
