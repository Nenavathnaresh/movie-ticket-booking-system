
export interface User {
    userId: string;
    name: string;
    email: string;
    phoneNumber: string;
}

export interface UserProfileUpdateRequest {
    name: string;
    phoneNumber: string;
}

export interface ChangePasswordRequest {
    currentPassword: string;
    newPassword: string;
    confirmNewPassword: string;
}
