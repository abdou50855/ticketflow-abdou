import { Component, ViewChild } from '@angular/core';
import { CustomerFormComponent } from '../customer-form/customer-form';
import { CustomerListComponent } from '../customer-list/customer-list';
import { Customer } from '../../services/customer';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CustomerFormComponent, CustomerListComponent],
  template: `
    <section class="split-view">
      <div class="panel-form">
        <app-customer-form [customerToEdit]="customerToEdit" (customerAdded)="refresh()"></app-customer-form>
      </div>
      <div class="panel-list">
        <app-customer-list (editClicked)="onEdit($event)"></app-customer-list>
      </div>
    </section>
  `
})
export class AdminComponent {
  @ViewChild(CustomerListComponent) customerList?: CustomerListComponent;
  customerToEdit: Customer | null = null;

  onEdit(customer: Customer) {
    this.customerToEdit = { ...customer };
  }

  refresh() {
    this.customerToEdit = null;
    this.customerList?.loadCustomers();
  }
}
