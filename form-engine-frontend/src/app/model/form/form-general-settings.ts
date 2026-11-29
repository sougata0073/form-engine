export interface FormGeneralSettings {
  published: boolean;
  acceptingResponse: boolean;
  canAnyoneEdit: boolean,
  canAnyoneRespond: boolean,
  responderNeedsToBeAuthenticated: boolean;
  notAcceptingResponseMessage: string | null;
  stopAcceptingResponseOn: string | null;
  responseLimit: number | null;
}
