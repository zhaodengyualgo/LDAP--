/** @vitest-environment jsdom */

import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { AuthMethod, User } from '@/api/types'

const routerMocks = vi.hoisted(() => ({
  navigate: vi.fn(),
  search: { returnTo: '/dashboard', reason: undefined as string | undefined },
}))

const authMethodsMock = vi.hoisted(() => vi.fn())
const passwordLoginMock = vi.hoisted(() => vi.fn())

vi.mock('@tanstack/react-router', () => ({
  Link: ({ children }: { children: unknown }) => children,
  useNavigate: () => routerMocks.navigate,
  useSearch: () => routerMocks.search,
}))

vi.mock('react-i18next', async () => {
  const actual = await vi.importActual<typeof import('react-i18next')>('react-i18next')
  return {
    ...actual,
    useTranslation: () => ({
      t: (key: string) => key,
      i18n: { resolvedLanguage: 'en' },
    }),
  }
})

vi.mock('lucide-react', () => ({
  Eye: () => null,
  EyeOff: () => null,
}))

vi.mock('@/api/client', () => ({
  getDirectAuthRuntimeConfig: () => ({ enabled: true, provider: 'ldap' }),
}))

vi.mock('@/features/auth/session-bootstrap-entry', () => ({
  SessionBootstrapEntry: () => null,
}))

vi.mock('@/features/auth/use-auth-methods', () => ({
  useAuthMethods: (...args: unknown[]) => authMethodsMock(...args),
}))

vi.mock('@/features/auth/use-password-login', () => ({
  usePasswordLogin: (...args: unknown[]) => passwordLoginMock(...args),
}))

import { LoginPage } from './login'

const testUser: User = {
  userId: 'user-1',
  displayName: 'Alice',
  platformRoles: ['USER'],
}

const localMethod: AuthMethod = {
  id: 'local-password',
  methodType: 'PASSWORD',
  provider: 'local',
  displayName: 'Local Account',
  actionUrl: '/api/v1/auth/local/login',
}

const ldapMethod: AuthMethod = {
  id: 'direct-ldap',
  methodType: 'DIRECT_PASSWORD',
  provider: 'ldap',
  displayName: 'Enterprise LDAP',
  actionUrl: '/api/v1/auth/direct/login',
}

const directLocalMethod: AuthMethod = {
  id: 'direct-local',
  methodType: 'DIRECT_PASSWORD',
  provider: 'local',
  displayName: 'Direct Local',
  actionUrl: '/api/v1/auth/direct/login',
}

const oauthMethod: AuthMethod = {
  id: 'oauth-github',
  methodType: 'OAUTH_REDIRECT',
  provider: 'github',
  displayName: 'GitHub',
  actionUrl: '/oauth2/authorization/github',
}

function createLoginMutation() {
  return {
    mutateAsync: vi.fn().mockResolvedValue(testUser),
    isPending: false,
    error: null as Error | null,
  }
}

describe('LoginPage', () => {
  let localLoginMutation: ReturnType<typeof createLoginMutation>
  let ldapLoginMutation: ReturnType<typeof createLoginMutation>

  beforeEach(() => {
    routerMocks.navigate.mockReset()
    authMethodsMock.mockReset()
    passwordLoginMock.mockReset()
    localLoginMutation = createLoginMutation()
    ldapLoginMutation = createLoginMutation()
    authMethodsMock.mockReturnValue({
      data: [localMethod, ldapMethod, directLocalMethod, oauthMethod],
      isLoading: false,
    })
    passwordLoginMock.mockImplementation((target?: { mode?: string; provider?: string }) => {
      if (target?.mode === 'direct' && target.provider === 'ldap') {
        return ldapLoginMutation
      }
      return localLoginMutation
    })
  })

  afterEach(() => cleanup())

  it('exports a named component function', () => {
    expect(typeof LoginPage).toBe('function')
  })

  it('renders password, LDAP, and OAuth login entries when all methods are available', () => {
    render(<LoginPage />)

    expect(screen.getByText('login.title')).toBeTruthy()
    expect(screen.getByRole('tab', { name: 'login.tabPassword' })).toBeTruthy()
    expect(screen.getByRole('tab', { name: 'login.tabLdap' })).toBeTruthy()
    expect(screen.getByRole('tab', { name: 'login.tabOAuth' })).toBeTruthy()
    expect(screen.queryByText('Direct Local')).toBeNull()
  })

  it('hides the LDAP entry when the methods catalog does not include the LDAP provider', () => {
    authMethodsMock.mockReturnValue({
      data: [localMethod, directLocalMethod, oauthMethod],
      isLoading: false,
    })

    render(<LoginPage />)

    expect(screen.getByRole('tab', { name: 'login.tabPassword' })).toBeTruthy()
    expect(screen.queryByRole('tab', { name: 'login.tabLdap' })).toBeNull()
    expect(screen.getByRole('tab', { name: 'login.tabOAuth' })).toBeTruthy()
  })

  it('submits the password tab to the local login mutation', async () => {
    render(<LoginPage />)

    fireEvent.change(screen.getByLabelText('login.username'), { target: { value: ' alice ' } })
    fireEvent.change(screen.getByLabelText('login.password'), { target: { value: 'secret' } })
    fireEvent.click(screen.getByRole('button', { name: 'login.submit' }))

    await waitFor(() => {
      expect(localLoginMutation.mutateAsync).toHaveBeenCalledWith({ username: 'alice', password: 'secret' })
    })
    expect(ldapLoginMutation.mutateAsync).not.toHaveBeenCalled()
    expect(routerMocks.navigate).toHaveBeenCalledWith({ to: '/dashboard' })
  })

  it('submits the LDAP tab to direct LDAP login', async () => {
    render(<LoginPage />)

    fireEvent.click(screen.getByRole('tab', { name: 'login.tabLdap' }))
    expect(screen.getByText('login.ldapHint')).toBeTruthy()

    fireEvent.change(screen.getByLabelText('login.username'), { target: { value: ' alice.ldap ' } })
    fireEvent.change(screen.getByLabelText('login.password'), { target: { value: 'ldap-secret' } })
    fireEvent.click(screen.getByRole('button', { name: 'login.ldapSubmit' }))

    await waitFor(() => {
      expect(ldapLoginMutation.mutateAsync).toHaveBeenCalledWith({ username: 'alice.ldap', password: 'ldap-secret' })
    })
    expect(localLoginMutation.mutateAsync).not.toHaveBeenCalled()
    expect(routerMocks.navigate).toHaveBeenCalledWith({ to: '/dashboard' })
  })
})
