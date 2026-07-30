import { useMutation, useQueryClient } from '@tanstack/react-query'
import { authApi } from '@/api/client'
import { ApiError } from '@/shared/lib/api-error'
import type { LocalLoginRequest, User } from '@/api/types'
import { clearSessionScopedQueries } from '@/features/notification/notification-session'

export type PasswordLoginTarget =
  | { mode: 'local' }
  | { mode: 'direct'; provider: string }

const DEFAULT_PASSWORD_LOGIN_TARGET: PasswordLoginTarget = { mode: 'local' }

/**
 * Password-login mutation for an explicitly selected authentication target.
 */
export function usePasswordLogin(target: PasswordLoginTarget = DEFAULT_PASSWORD_LOGIN_TARGET) {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (request: LocalLoginRequest) => {
      if (target.mode === 'direct') {
        return authApi.directLogin(target.provider, request)
      }
      return authApi.localLogin(request)
    },
    onSuccess: (user) => {
      clearSessionScopedQueries(queryClient)
      queryClient.setQueryData<User | null>(['auth', 'me'], user)
    },
    onError: (error) => {
      // Keep invalid credentials on the login page instead of falling back to the
      // global 401 redirect handler used for background API requests.
      if (error instanceof ApiError) {
        return
      }
    },
  })
}
