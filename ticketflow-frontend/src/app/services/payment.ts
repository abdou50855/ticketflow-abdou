import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Payment {
  id?: number;
  bookingId: number;
  amount: number;
  status?: string;
}

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private apiUrl = '/api/payments';

  constructor(private http: HttpClient) {}

  simulatePayment(bookingId: number, amount: number, success: boolean): Observable<Payment> {
    return this.http.post<Payment>(`${this.apiUrl}/pay`, { bookingId, amount, success });
  }
}
