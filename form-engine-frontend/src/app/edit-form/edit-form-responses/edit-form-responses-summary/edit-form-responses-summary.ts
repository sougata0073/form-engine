import { Component, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { EditFormResponseSummaryWrapper } from './edit-form-response-summary-wrapper/edit-form-response-summary-wrapper';
import { FormResponseService } from '../../../service/form-response-service';
import { ActivatedRoute } from '@angular/router';
import { ResponseSummaryRes } from '../../../model/edit-form/responses/summary/response-summary-res';
import { MatProgressSpinner } from '@angular/material/progress-spinner';
import { FormResponseServiceShared } from '../../../service/form-response-service-shared';
import { StreamingService } from '../../../service/streaming-service';

@Component({
  selector: 'app-edit-form-responses-summary',
  imports: [EditFormResponseSummaryWrapper, MatProgressSpinner],
  templateUrl: './edit-form-responses-summary.html',
  styleUrl: './edit-form-responses-summary.scss',
})
export class EditFormResponsesSummary implements OnInit, OnDestroy {
  formId = signal<string | null>(null);

  private activatedRoute = inject(ActivatedRoute);
  private responseService = inject(FormResponseService);
  protected formResponseServiceShared = inject(FormResponseServiceShared);
  private streamingService = inject(StreamingService);

  protected responseSummaries = signal<ResponseSummaryRes | null>(null);

  private formResponseChangeCallbackId = crypto.randomUUID()

  ngOnInit() {
    this.activatedRoute.parent!.parent!.paramMap.subscribe((params) => {
      this.formId.set(params.get('formId')!);

      this.responseService.getResponseSummaries(this.formId()!, (res) => {
        this.responseSummaries.set(res);
      });

      this.streamingService.addFormResponseChangeCallback(this.formResponseChangeCallbackId, () => {
        this.responseService.getResponseSummaries(this.formId()!, (res) => {
          this.responseSummaries.set(res);
        });
      });
    });
  }

  ngOnDestroy(): void {
    this.streamingService.removeFormResponseChangeCallback(this.formResponseChangeCallbackId)
  }
}
