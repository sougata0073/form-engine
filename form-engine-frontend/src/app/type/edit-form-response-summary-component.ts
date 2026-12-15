import { Directive, inject, input, OnChanges, signal, SimpleChanges } from '@angular/core';
import { ResponseSummary } from '../model/edit-form/responses/summary/response-summary';
import { FormResponseService } from '../service/form-response-service';

@Directive()
export abstract class EditFormResponseSummaryComponent<
  R extends ResponseSummary,
> implements OnChanges {
  formId = input.required<string>();
  responseSummary = input.required<R>();

  protected formResponseService = inject(FormResponseService);

  protected listStyle = signal<Record<string, string>>({
    'max-height': '520px',
  });

  abstract onReesponseSummaryChange(): void;

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['responseSummary']) {
      this.onReesponseSummaryChange();
    }
  }
}
