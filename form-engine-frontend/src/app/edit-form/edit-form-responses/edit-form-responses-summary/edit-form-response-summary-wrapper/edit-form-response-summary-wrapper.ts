import {
  Component,
  ComponentRef,
  inject,
  input,
  OnChanges,
  OnInit,
  SimpleChanges,
  viewChild,
  ViewContainerRef,
} from '@angular/core';
import { FormResponseSummaryComponentFactory } from '../../../../service/form-response-summary-component-factory';
import { MatCard, MatCardContent } from '@angular/material/card';
import { AnyResponseSummaryRes } from '../../../../type/any-response-summary-res';

@Component({
  selector: 'app-edit-form-response-summary-wrapper',
  imports: [MatCard, MatCardContent],
  templateUrl: './edit-form-response-summary-wrapper.html',
  styleUrl: './edit-form-response-summary-wrapper.scss',
})
export class EditFormResponseSummaryWrapper implements OnInit, OnChanges {
  formId = input.required<string>();
  responseSummary = input.required<AnyResponseSummaryRes>();

  private componentHost = viewChild('componentHost', { read: ViewContainerRef });

  private componentFactory = inject(FormResponseSummaryComponentFactory);

  private createdComponentRef?: ComponentRef<unknown>;

  ngOnInit() {
    this.componentFactory
      .getComponent(this.responseSummary().questionType)
      .then((componentClass) => {
        this.createdComponentRef = this.componentHost()?.createComponent(componentClass);

        this.createdComponentRef?.setInput('formId', this.formId());
        this.createdComponentRef?.setInput('responseSummary', this.responseSummary());
      });
  }

  ngOnChanges(changes: SimpleChanges): void {
    const responseSummaryChange = changes['responseSummary'];

    if (responseSummaryChange && !responseSummaryChange.isFirstChange()) {
      this.createdComponentRef?.setInput('responseSummary', this.responseSummary());
    }
  }
}
