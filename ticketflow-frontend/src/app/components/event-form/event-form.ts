import { Component, EventEmitter, Output, Input, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { EventService, Event } from '../../services/event';
import { httpMessage } from '../../shared/format';

@Component({
  selector: 'app-event-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './event-form.html',
  styleUrl: './event-form.css'
})
export class EventFormComponent implements OnChanges {
  @Output() eventAdded = new EventEmitter<void>();
  @Input() eventToEdit: Event | null = null;

  eventForm: FormGroup;
  isEditMode = false;

  constructor(private fb: FormBuilder, private eventService: EventService) {
    this.eventForm = this.fb.group({
      title: ['', Validators.required],
      description: [''],
      venue: ['', Validators.required],
      date: ['', Validators.required],
      capacity: [100, [Validators.required, Validators.min(1)]],
      free: [false],
      price: [0, [Validators.required, Validators.min(0)]]
    });

    this.eventForm.get('free')?.valueChanges.subscribe((isFree: boolean) => {
      const priceCtrl = this.eventForm.get('price');
      if (isFree) {
        priceCtrl?.setValue(0);
        priceCtrl?.disable();
      } else {
        priceCtrl?.enable();
      }
    });
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['eventToEdit'] && this.eventToEdit) {
      this.isEditMode = true;
      const dateObj = new Date(this.eventToEdit.date);
      const formattedDate = dateObj.toISOString().slice(0, 16);
      const isFree = Boolean(this.eventToEdit.free || this.eventToEdit.price === 0);

      this.eventForm.patchValue({
        ...this.eventToEdit,
        free: isFree,
        date: formattedDate
      });
    }
  }

  onSubmit() {
    if (this.eventForm.valid) {
      const raw = this.eventForm.getRawValue();
      const isFree = Boolean(raw.free || Number(raw.price) <= 0);
      const eventData: Event = {
        ...raw,
        free: isFree,
        price: isFree ? 0 : Number(raw.price),
        date: new Date(raw.date).toISOString()
      };

      if (this.isEditMode && this.eventToEdit && this.eventToEdit.id) {
        this.eventService.updateEvent(this.eventToEdit.id, eventData).subscribe({
          next: () => {
            alert('Événement modifié avec succès !');
            this.resetForm();
            this.eventAdded.emit();
          },
          error: (err) => {
            console.error(err);
            alert(httpMessage(err));
          }
        });
      } else {
        this.eventService.createEvent(eventData).subscribe({
          next: () => {
            alert('Événement ajouté avec succès !');
            this.resetForm();
            this.eventAdded.emit();
          },
          error: (err) => {
            console.error(err);
            alert(httpMessage(err));
          }
        });
      }
    }
  }

  resetForm() {
    this.isEditMode = false;
    this.eventToEdit = null;
    this.eventForm.reset({ capacity: 100, free: false, price: 0 });
    this.eventForm.get('price')?.enable();
  }
}
