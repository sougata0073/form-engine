import { inject, Injectable } from '@angular/core';
import { CommonConstant } from '../constant/common-contant';
import { SseNames } from '../constant/sse-names';
import { Event, EventSourcePolyfill } from 'event-source-polyfill';
import { AuthService } from './auth-service';

@Injectable({
  providedIn: 'root',
})
export class StreamingService {
  private authService = inject(AuthService);

  private formResponseChangeEventSource: EventSourcePolyfill | null = null;
  private formResponseChangeCallbacks: { cbId: string; cb: (ev: Event) => void }[] = [];

  subscribeFormResponseChange(formId: string) {
    const url = CommonConstant.SERVER_URL + `api/v1/streams/form-responses/change/${formId}`;
    const authHeader = `Bearer ${this.authService.getJwt()}`;

    const eventSource = new EventSourcePolyfill(url, {
      headers: {
        Authorization: authHeader,
      },
    });

    eventSource.onerror = () => {
      eventSource.close();
    };

    eventSource.addEventListener(SseNames.FORM_RESPONSE_CHANGED, (event) =>
      this.formResponseChangeCallbacks.forEach((item) => item.cb(event)),
    );
  }

  addFormResponseChangeCallback(cbId: string, cb: (ev: Event) => void) {
    this.formResponseChangeCallbacks.push({ cbId: cbId, cb: cb });
  }

  removeFormResponseChangeCallback(cbId: string) {
    this.formResponseChangeCallbacks = this.formResponseChangeCallbacks.filter(
      (item) => item.cbId !== cbId,
    );
  }

  unsubscribeFormResponseChange() {
    this.formResponseChangeCallbacks = [];
    this.formResponseChangeEventSource?.close();
  }
}
