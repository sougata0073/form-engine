create index if not exists idx_questions_form_id
    on form_schema.questions(form_id);

create index if not exists idx_questions_form_id_question_type
    on form_schema.questions(form_id, question_type);

create index if not exists idx_questions_id_form_id
    on form_schema.questions(id, form_id);

create index if not exists idx_forms_user_id
    on form_schema.forms(user_id);

create index if not exists idx_form_accessors_form_id
    on form_schema.form_accessors(form_id);

create index if not exists idx_questions_form_id_order_index
    on form_schema.questions(form_id, order_index);

create index if not exists idx_checkbox_options_checkbox_question_id
    on form_schema.checkbox_options(checkbox_question_id);

create index if not exists idx_dropdown_options_dropdown_question_id
    on form_schema.dropdown_options(dropdown_question_id);

create index if not exists idx_multiple_choice_options_multiple_choice_question_id
    on form_schema.multiple_choice_options(multiple_choice_question_id);

create index if not exists idx_multiple_choice_grid_rows_multiple_choice_grid_question_id
    on form_schema.multiple_choice_grid_rows(multiple_choice_grid_question_id);

create index if not exists idx_multiple_choice_grid_columns_multiple_choice_grid_question_id
    on form_schema.multiple_choice_grid_columns(multiple_choice_grid_question_id);

create index if not exists idx_tick_box_grid_rows_tick_box_grid_question_id
    on form_schema.tick_box_grid_rows(tick_box_grid_question_id);

create index if not exists idx_tick_box_grid_columns_tick_box_grid_question_id
    on form_schema.tick_box_grid_columns(tick_box_grid_question_id);