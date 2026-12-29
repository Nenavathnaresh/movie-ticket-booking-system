
export interface LoginRequest {
    email: string;
    password: string;
}

export interface RegisterRequest {
    name: string;
    email: string;
    phoneNumber: string;
    password: string;
}

export interface LoginResponse {
    userId: string;
    name: string;
    email: string;
    role: string;
    token: string;
    tokenType: string;
    refreshToken: string;
}

export interface RefreshTokenRequest {
    refreshToken: string;
}

export interface RefreshTokenResponse {
    token: string;
    tokenType: string;
    refreshToken: string;
}

export interface LogoutRequest {
    refreshToken: string;
}
