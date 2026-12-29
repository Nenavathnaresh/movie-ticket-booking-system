export type MovieStatus = 'NOW_SHOWING' | 'UPCOMING';

export interface CastMember {
    name: string;
    role: string;
    characterName: string | null;
    imageUrl: string | null;
    displayOrder: number;
}

export interface MovieResponse {
    id: string;
    title: string;
    subtitle: string | null;
    durationInMinutes: number;
    language: string;
    genres: string[];
    rating: number | null;
    status: MovieStatus;
    featured: boolean;
    posterUrl: string | null;
    backdropUrl: string | null;
    releaseYear: number | null;
    overview: string | null;
    director: string | null;
    producer: string | null;
    cast: CastMember[];
}
