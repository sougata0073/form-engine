BEGIN;

INSERT INTO form_schema.forms (id, name, title, description, user_id, last_opened_on, created_at)
VALUES ('8e48be64-1f98-43ab-bda1-b80c6f0c5f76',
        'Untitled form',
        'All 14 questions',
        'All 14 questions description',
        '9427f317-8b2f-4990-ba25-ba1922983613',
        '2026-10-24 12:30:52.498311+00',
        '2026-10-20 12:30:53.306338+00') ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.form_default_settings (user_id, default_email_collection_option,
                                               make_questions_required_by_default)
VALUES ('9427f317-8b2f-4990-ba25-ba1922983613',
        'OFF',
        false) ON CONFLICT (user_id) DO NOTHING;

INSERT INTO form_schema.form_general_settings (form_id, published,
                                               accepting_response,
                                               responder_needs_to_be_authenticated, can_anyone_edit, can_anyone_respond)
VALUES ('8e48be64-1f98-43ab-bda1-b80c6f0c5f76',
        TRUE,
        TRUE,
        FALSE, FALSE, TRUE) ON CONFLICT (form_id) DO NOTHING;

INSERT INTO form_schema.form_presentation_settings (form_id, show_progress_bar, shuffle_question_order,
                                                    show_link_to_submit_another_response,
                                                    share_response_summary_with_responders,
                                                    disable_auto_save_for_all_respondents,
                                                    response_saved_confirmation_message)
VALUES ('8e48be64-1f98-43ab-bda1-b80c6f0c5f76',
        FALSE,
        FALSE,
        TRUE,
        FALSE,
        FALSE,
        'Your response has been recorded') ON CONFLICT (form_id) DO NOTHING;

INSERT INTO form_schema.form_quiz_settings (form_id, is_quiz, release_marks_option,
                                            responders_can_see_incorrect_answers, responders_can_see_correct_answers,
                                            responders_can_see_points_received, question_point_value)
VALUES ('8e48be64-1f98-43ab-bda1-b80c6f0c5f76',
        FALSE,
        'IMMEDIATELY',
        TRUE,
        TRUE,
        TRUE,
        0) ON CONFLICT (form_id) DO NOTHING;

INSERT INTO form_schema.form_response_settings (form_id, email_collection_option, response_copy_send_option,
                                                is_response_editable, single_response_only)
VALUES ('8e48be64-1f98-43ab-bda1-b80c6f0c5f76',
        'OFF',
        'OFF',
        FALSE,
        FALSE) ON CONFLICT (form_id) DO NOTHING;

INSERT INTO form_schema.form_accessors (id, user_id, role, form_id)
VALUES (176543210987654321, '9427f317-8b2f-4990-ba25-ba1922983613', 'OWNER',
        '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.questions
VALUES (901810018596644537, '2026-10-24 12:31:03.257745+00', '2026-10-24 12:35:04.166194+00', NULL, 0, 'Short answer',
        'SHORT_ANSWER', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901810029600630523, '2026-10-24 12:31:05.882695+00', '2026-10-24 12:35:18.500196+00', NULL, 1, 'Paragraph',
        'PARAGRAPH', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901810039526221537, '2026-10-24 12:31:08.243518+00', '2026-10-24 12:35:37.342999+00', NULL, 3, 'Checkbox',
        'CHECKBOX', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901810043857069684, '2026-10-24 12:31:09.275974+00', '2026-10-24 12:35:47.275979+00', NULL, 4, 'Dropdown',
        'DROPDOWN', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901811237608187870, '2026-10-24 12:35:53.888514+00', '2026-10-24 12:36:00.447328+00', NULL, 5, 'File upload',
        'FILE_UPLOAD', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901811271966058235, '2026-10-24 12:36:02.07982+00', '2026-10-24 12:36:08.2408+00', NULL, 6, 'Linear scale',
        'LINEAR_SCALE', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901811316320823033, '2026-10-24 12:36:12.654989+00', '2026-10-24 12:36:18.051875+00', NULL, 7, 'Rating',
        'RATING', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901811351389398641, '2026-10-24 12:36:21.015618+00', '2026-10-24 12:36:28.517486+00', NULL, 8,
        'Multiple choice grid', 'MULTIPLE_CHOICE_GRID', false,
        '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901811412437493473, '2026-10-24 12:36:35.570916+00', '2026-10-24 12:36:41.497563+00', NULL, 9, 'Tick box grid',
        'TICK_BOX_GRID', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901811468880242411, '2026-10-24 12:36:49.028478+00', '2026-10-24 12:36:53.281387+00', NULL, 10, 'Date', 'DATE',
        false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901811485972031230, '2026-10-24 12:36:53.102817+00', '2026-10-24 12:36:57.323366+00', NULL, 11, 'Time', 'TIME',
        false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901811506987361990, '2026-10-24 12:36:58.113523+00', '2026-10-24 12:37:03.725185+00', NULL, 12, 'Date time',
        'DATE_TIME', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901811532184872589, '2026-10-24 12:37:04.120466+00', '2026-10-24 12:37:09.9174+00', NULL, 13, 'Duration',
        'DURATION', false, '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.questions
VALUES (901810035783034619, '2026-10-24 12:31:07.350554+00', '2026-10-24 12:44:45.609696+00', NULL, 2,
        'Multiple choice', 'MULTIPLE_CHOICE', false,
        '8e48be64-1f98-43ab-bda1-b80c6f0c5f76') ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.checkboxes
VALUES ('{"@class": "com.sougata.form_engine.dto.validation.config.NoneValidationConfig", "errorText": null, "validationId": "CHECKBOX_NONE"}',
        901810039526221537) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.checkbox_options
VALUES (901811150457071296, 'Option 1', 0, 901810039526221537) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.checkbox_options
VALUES (901811169478239915, 'Option 2', 1, 901810039526221537) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.checkbox_options
VALUES (901811171191383804, 'Option 3', 2, 901810039526221537) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.checkbox_options
VALUES (901811172674299638, 'Option 4', 3, 901810039526221537) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.checkbox_options
VALUES (901811174861399798, 'Option 5', 4, 901810039526221537) ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.date_times
VALUES (901811506987361990) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.dates
VALUES (901811468880242411) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.dropdowns
VALUES (901810043857069684) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.dropdown_options
VALUES (901811193823848442, 'Option 1', 0, 901810043857069684) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.dropdown_options
VALUES (901811211599308461, 'Option 2', 1, 901810043857069684) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.dropdown_options
VALUES (901811213501654655, 'Option 3', 2, 901810043857069684) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.dropdown_options
VALUES (901811217400030943, 'Option 4', 3, 901810043857069684) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.dropdown_options
VALUES (901811219172353778, 'Option 5', 4, 901810043857069684) ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.durations
VALUES (901811532184872589) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.file_uploads
VALUES (10485760, 901811237608187870) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.linear_scales
VALUES (1, 10, 901811271966058235) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.multiple_choice_grids
VALUES (false, 901811351389398641) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811359981201115, 'Column 1', 0, 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811391966963319, 'Column 2', 1, 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811393525376734, 'Column 3', 2, 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811395251103356, 'Column 4', 3, 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811396675299294, 'Column 5', 4, 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811398380054505, 'Column 6', 5, 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811400211097281, 'Column 7', 6, 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811403509687989, 'Column 8', 7, 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811405114238696, 'Column 9', 8, 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_columns
VALUES (901811408182142673, 'Column 10', 9, 901811351389398641) ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.multiple_choice_grid_rows
VALUES (901811359981201116, 0, 'Row 1', 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_rows
VALUES (901811383515440895, 1, 'Row 2', 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_rows
VALUES (901811385312929437, 2, 'Row 3', 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_rows
VALUES (901811388548605948, 3, 'Row 4', 901811351389398641) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_grid_rows
VALUES (901811390245430994, 4, 'Row 5', 901811351389398641) ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.multiple_choices
VALUES (901810035783034619) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.multiple_choice_options
VALUES (901811112188241659, 'Option 1', 0, 901810035783034619) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_options
VALUES (901811134141229033, 'Option 2', 1, 901810035783034619) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_options
VALUES (901811135804040849, 'Option 3', 2, 901810035783034619) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_options
VALUES (901811137765107421, 'Option 4', 3, 901810035783034619) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.multiple_choice_options
VALUES (901811140308723375, 'Option 5', 4, 901810035783034619) ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.paragraphs
VALUES ('{"@class": "com.sougata.form_engine.dto.validation.config.NoneValidationConfig", "errorText": null, "validationId": "PARAGRAPH_NONE"}',
        901810029600630523) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.ratings
VALUES (5, 'HEART', 901811316320823033) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.short_answers
VALUES ('{"@class": "com.sougata.form_engine.dto.validation.config.NoneValidationConfig", "errorText": null, "validationId": "SHORT_ANSWER_NONE"}',
        901810018596644537) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.tick_box_grids
VALUES (false, 901811412437493473) ON CONFLICT (question_id) DO NOTHING;

INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811418441410295, 'Column 1', 0, 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811447503742947, 'Column 2', 1, 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811448969881332, 'Column 3', 2, 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811450599139047, 'Column 4', 3, 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811454057572302, 'Column 5', 4, 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811455602943675, 'Column 6', 5, 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811457517872767, 'Column 7', 6, 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811459356845800, 'Column 8', 7, 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811461305329636, 'Column 9', 8, 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_columns
VALUES (901811464989796091, 'Column 10', 9, 901811412437493473) ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.tick_box_grid_rows
VALUES (901811418445604573, 0, 'Row 1', 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_rows
VALUES (901811440117573620, 1, 'Row 2', 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_rows
VALUES (901811441457882835, 2, 'Row 3', 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_rows
VALUES (901811443191998162, 3, 'Row 4', 901811412437493473) ON CONFLICT (id) DO NOTHING;
INSERT INTO form_schema.tick_box_grid_rows
VALUES (901811445186619133, 4, 'Row 5', 901811412437493473) ON CONFLICT (id) DO NOTHING;

INSERT INTO form_schema.times
VALUES (901811485972031230) ON CONFLICT (question_id) DO NOTHING;

COMMIT;