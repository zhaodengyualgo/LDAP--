/** @vitest-environment jsdom */

import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { createElement } from 'react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { ReactNode } from 'react'
import type { LocalLoginRequest, User } from '@/api/types'
import * as passwordLogin from './use-password-login'

const apiMocks = vi.hoisted(() => ({
  directLogin: vi.fn(),
  localLogin: vi.fn(),
  clearSessionScopedQueries: vi.fn(),
}))

vi.mock('@/api/client', () => ({
  authApi: {
    directLogin: apiMocks.directLogin,
    localLogin: apiMocks.localLogin,
  },
}))

vi.mock('@/features/notification/notification-session', () => ({
  clearSessionScopedQueries: apiMocks.clearSessionScopedQueries,
}))

const testUser: User = {
  userId: 'user-1',
  displayName: 'Alice',
  platformRoles: ['USER'],
}

function renderWithQueryClient(children: ReactNode) {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })

  return render(createElement(QueryClientProvider, { client: queryClient }, children))
}

function LoginHarness({ mode }: { mode: 'local' | 'ldap' }) {
  const mutation = mode === 'local'
    ? passwordLogin.usePasswordLogin({ mode: 'local' })
    : passwordLogin.usePasswordLogin({ mode: 'direct', provider: 'ldap' })
  const request: LocalLoginRequest = { username: 'alice', password: 'secret' }

  return createElement(
    'button',
    {
      type: 'button',
      onClick: () => {
        void mutation.mutateAsync(request)
      },
    },
    'submit',
  )
}

describe('use-password-login module exports', () => {
  beforeEach(() => {
    apiMocks.directLogin.mockReset()
    apiMocks.localLogin.mockReset()
    apiMocks.clearSessionScopedQueries.mockReset()
    apiMocks.directLogin.mockResolvedValue(testUser)
    apiMocks.localLogin.mockResolvedValue(testUser)
  })

  afterEach(() => cleanup())

  it('exports usePasswordLogin hook', () => {
    expect(passwordLogin.usePasswordLogin).toBeTypeOf('function')
  })

  it('submits local password login when the local mode is selected', async () => {
    renderWithQueryClient(createElement(LoginHarness, { mode: 'local' }))

    fireEvent.click(screen.getByRole('button', { name: 'submit' }))

    await waitFor(() => {
      expect(apiMocks.localLogin).toHaveBeenCalledWith({ username: 'alice', password: 'secret' })
    })
    expect(apiMocks.directLogin).not.toHaveBeenCalled()
  })

  it('submits direct LDAP login when the LDAP provider is selected', async () => {
    renderWithQueryClient(createElement(LoginHarness, { mode: 'ldap' }))

    fireEvent.click(screen.getByRole('button', { name: 'submit' }))

    await waitFor(() => {
      expect(apiMocks.directLogin).toHaveBeenCalledWith('ldap', { username: 'alice', password: 'secret' })
    })
    expect(apiMocks.localLogin).not.toHaveBeenCalled()
  })
})
