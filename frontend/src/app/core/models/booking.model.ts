export type BookingStatus =
    | 'PENDING'
    | 'CONFIRMED'
    | 'CANCELLED'
    | 'FAILED';

export interface BookingResponse {
    bookingId: string;
    movieTitle: string;
    theatreName: string;
    screenName: string;
    showStartTime: string;
    seatNumbers: string[];
    totalAmount: number;
    bookingStatus: BookingStatus;
    bookingTime: string;
}

export interface PageResponse<T> {
    content: T[];
    currentPage: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
    first: boolean;
    last: boolean;
}

export interface BookingHistoryParams {
    page?: number;
    size?: number;
    status?: BookingStatus;
    fromDate?: string;
    toDate?: string;
    sortBy?: string;
    direction?: 'ASC' | 'DESC';
}

export interface BookingSeatResponse {
    seatNumber: string;
    seatType: string;
    price: number;
}

export interface PaymentResponse {
    paymentId: string;
    bookingId: string;
    amount: number;
    paymentMethod: string;
    paymentStatus: string;
    transactionId: string | null;
    paymentTime: string | null;
}

export interface BookingDetailsResponse {
    bookingId: string;

    movieTitle: string;
    movieLanguage: string;
    movieGenre: string;

    theatreName: string;
    screenName: string;
    showStartTime: string;
    showEndTime: string;

    seats: BookingSeatResponse[];

    totalAmount: number;
    bookingStatus: BookingStatus;
    bookingTime: string;

    payment: PaymentResponse | null;
}

export interface TicketResponse {
    ticketId: string;
    ticketNumber: string;
    generatedAt: string;
    ticketStatus: string;
    bookingDetails: BookingDetailsResponse;
}

export interface CreateBookingRequest {
    userId: string;
    showId: string;
    showSeatIds: string[];
}

export type PaymentMethod = 'UPI' | 'CARD' | 'NET_BANKING' | 'WALLET';

export interface InitiatePaymentRequest {
    bookingId: string;
    paymentMethod: PaymentMethod;
}

export interface MarkPaymentSuccessRequest {
    transactionId: string;
}
