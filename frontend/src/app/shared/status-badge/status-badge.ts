import { Component, input } from '@angular/core';
import { OrderStatus } from '../../core/model';

@Component({
  imports: [],
  selector: 'app-status-badge',
  styleUrl: './status-badge.css',
  templateUrl: './status-badge.html',
})
export class StatusBadge {
    status = input.required<OrderStatus>();

}
