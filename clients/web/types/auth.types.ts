export type UserRole = 'AGENT' | 'SUPERVISOR' | 'ADMIN';

export interface User {
  id: string;
  username: string;
  displayName: string;
  role: UserRole;
  active: boolean;
  mustChangePassword: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export type PublicUser = User;

export interface LoginRequest {
  username: string;
  password: string;
  deviceId?: string;
}

export interface RefreshRequest {
  refreshToken: string;
}

export interface LogoutRequest {
  refreshToken: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}

export interface CreateUserRequest {
  username: string;
  displayName: string;
  password: string;
  role: UserRole;
}

export interface UpdateUserRequest {
  displayName: string;
  role: UserRole;
}

export interface ResetPasswordRequest {
  password: string;
}

export interface AuthResponse {
  accessToken?: string;
  refreshToken?: string;
  accessTokenExpiresAt?: string;
  user: PublicUser;
}
