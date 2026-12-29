import { ApplicationConfig, importProvidersFrom } from '@angular/core';
import { provideRouter, withInMemoryScrolling } from '@angular/router';

import { routes } from './app.routes';
import {
  LucideAngularModule,
  Clapperboard, Home, Film, Building2, Ticket, TicketCheck,
  Search, MapPin, ChevronDown, ChevronLeft, ChevronRight,
  UserRound, LogOut, X, Eye, EyeOff,
  Instagram, Facebook, Youtube, Mail, Phone,
  AlertCircle, Armchair, CalendarDays, Clock, Filter, Monitor, RefreshCw, RotateCcw
} from 'lucide-angular';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authInterceptor } from './core/interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(
      routes,
      withInMemoryScrolling({
        scrollPositionRestoration: 'top',
        anchorScrolling: 'enabled'
      })
    ),
    provideHttpClient(withInterceptors([authInterceptor])),
    importProvidersFrom(LucideAngularModule.pick({
      Clapperboard, Home, Film, Building2, Ticket, TicketCheck,
      Search, MapPin, ChevronDown, ChevronLeft, ChevronRight,
      UserRound, LogOut, X, Eye, EyeOff,
      Instagram, Facebook, Youtube, Mail, Phone,
      AlertCircle, Armchair, CalendarDays, Clock, Filter, Monitor, RefreshCw, RotateCcw
    }))
  ]
};
