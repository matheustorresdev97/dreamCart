import { QueryClientProvider } from '@tanstack/react-query'
import { AuthProvider } from '@/features/auth/context'
import { queryClient } from '@/lib/query-client'

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>{null}</AuthProvider>
    </QueryClientProvider>
  )
}

export default App
