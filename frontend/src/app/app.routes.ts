import { Routes } from '@angular/router';
import { guestGuard } from './core/guards/guest.guard';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [

    {
        path: '',
        loadComponent: () =>
            import('./features/home/home.component')
                .then(m => m.HomeComponent)
    },
    {
        path: 'movies/:id',
        loadComponent: () =>
            import('./features/movie-details/movie-details.component')
                .then(m => m.MovieDetailsComponent)
    },
    {
        path: 'movies',
        loadComponent: () =>
            import('./features/movies/movies.component')
                .then(m => m.MoviesComponent)
    },

    {
        path: 'theatres',
        loadComponent: () =>
            import('./features/theatres/theatres.component')
                .then(m => m.TheatresComponent),
        data: { title: 'Explore Theatres' }
    },

    {
        path: 'bookings',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./features/bookings/bookings/bookings.component')
                .then(m => m.BookingsComponent),
        data: { title: 'My Bookings' }
    },
    {
        path: 'seat-selection',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./features/seat-selection/seat-selection.component')
                .then(m => m.SeatSelectionComponent)
    },
    {
        path: 'payment',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./features/payment/payment.component')
                .then(m => m.PaymentComponent)
    },
    {
        path: 'booking-confirmation',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./features/booking-confirmation/booking-confirmation.component')
                .then(m => m.BookingConfirmationComponent)
    },
    {
        path: 'booking-details/:bookingId',
        loadComponent: () => import('./features/booking-details/booking-details.component').then(m => m.BookingDetailsComponent),
        canActivate: [authGuard]
    },
    {
        path: 'ticket/:bookingId',
        loadComponent: () => import('./features/ticket-details/ticket-details.component').then(m => m.TicketDetailsComponent),
        canActivate: [authGuard]
    },
    {
        path: 'profile',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./features/profile/profile.component')
                .then(m => m.ProfileComponent),
        data: { title: 'My Profile' }
    },
    {
        path: 'login',
        canActivate: [guestGuard],
        loadComponent: () =>
            import('./features/auth/login/login.component')
                .then(m => m.LoginComponent),
        data: { title: 'Login' }
    },
    {
        path: 'register',
        canActivate: [guestGuard],
        loadComponent: () =>
            import('./features/auth/register/register.component')
                .then(m => m.RegisterComponent),
        data: { title: 'Register' }
    },

    {
        path: '**',
        redirectTo: ''
    }

];