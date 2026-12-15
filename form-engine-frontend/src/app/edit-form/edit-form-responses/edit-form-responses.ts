import { Component, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { EditFormResponsesHeader } from './edit-form-responses-header/edit-form-responses-header';
import { ActivatedRoute, RouterOutlet } from '@angular/router';
import { MatCard, MatCardContent } from '@angular/material/card';
import { FormResponseServiceShared } from '../../service/form-response-service-shared';
import { StreamingService } from '../../service/streaming-service';

@Component({
  selector: 'app-edit-form-responses',
  imports: [EditFormResponsesHeader, RouterOutlet, MatCard, MatCardContent],
  templateUrl: './edit-form-responses.html',
  styleUrl: './edit-form-responses.scss',
})
export class EditFormResponses implements OnInit, OnDestroy {
  formId = signal<string>('');

  protected formResponseServiceShared = inject(FormResponseServiceShared);
  protected activatedRoute = inject(ActivatedRoute);
  protected streamingService = inject(StreamingService);

  protected formResponseCount = this.formResponseServiceShared.formResponseCount;

  private formResponseChangeCallbackId = crypto.randomUUID();

  ngOnInit(): void {
    this.activatedRoute.parent!.paramMap.subscribe((params) => {
      this.formId.set(params.get('formId')!);

      this.formResponseServiceShared.getFormResponseCount(this.formId()!, (res) => {});

      this.streamingService.subscribeFormResponseChange(this.formId()!);

      this.streamingService.addFormResponseChangeCallback(this.formResponseChangeCallbackId, () => {
        this.formResponseServiceShared.getFormResponseCount(this.formId()!, (res) => {});
      });
    });
  }

  ngOnDestroy(): void {
    this.streamingService.removeFormResponseChangeCallback(this.formResponseChangeCallbackId);
    this.streamingService.unsubscribeFormResponseChange();
  }
}
