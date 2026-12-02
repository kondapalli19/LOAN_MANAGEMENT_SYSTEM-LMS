import { NgIf, NgClass, NgTemplateOutlet } from '@angular/common';
import { Component, Input, Output, EventEmitter, TemplateRef } from '@angular/core';

@Component({
  selector: 'app-confirm-modal',
  standalone: true,
  imports: [NgIf, NgClass, NgTemplateOutlet],
  templateUrl: './confirm-modal.component.html',
  styleUrl: './confirm-modal.component.css'
})
export class ConfirmModalComponent {

  @Input() isOpen: boolean = false;
  @Input() type: string = 'Confirm';
  @Input() heading: string = 'Confirm';
  @Input() description: string = '';
  @Input() confirmText: string = 'Yes, Confirm';
  @Input() cancelText: string = 'No, Cancel';

  @Input() rejectionReasonTemplate: TemplateRef<any> | null = null;

  @Output() confirm = new EventEmitter<void>();
  @Output() cancel = new EventEmitter<void>();
  @Input() rejectText: string = 'Reject';
  @Output() reject = new EventEmitter<void>();

  onConfirm() {
    this.confirm.emit();
  }

  onCancel() {
    this.cancel.emit();
  }

  onReject() {
  this.reject.emit();
}

}
