export type SeatStatus = 'AVAILABLE' | 'BOOKED' | 'LOCKED' | 'RESERVED' | string;

export interface SeatResponse {
    seatId: string;
    screenId: string;
    screenName: string;
    seatNumber: string;
    row: string;
    seatType: string;
}

export interface ShowSeatResponse {
    showSeatId: string;
    showId: string;
    seatId: string;
    seatNumber: string;
    row: string;
    seatType: string;
    price: number;
    status: SeatStatus;
}
