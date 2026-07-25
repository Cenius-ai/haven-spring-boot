# USAGE — Haven

## Survey List (`/`)

The home page shows all surveys in a card grid. Each card displays the title, description, publish status, response count, and action buttons:

- **Edit** — open the drag‑and‑drop builder to modify questions
- **Respond** — fill out the survey as a respondent
- **Responses** — view all submitted responses in a table
- **Delete** — remove the survey and all its data

Use the **"New Survey"** button to create a fresh survey.

## Building a Survey (`/surveys/new` or `/surveys/{id}/edit`)

1. Enter a **title** and **description** at the top
2. Click **"Add Question"** to insert a new field
3. Choose the question **type**: Text, Textarea, Select, Checkbox, or Radio
4. Fill in the **label** and (for choice types) comma‑separated **options**
5. Toggle **required** if the field must be completed
6. **Drag** questions by their handle (⋮⋮) to reorder them
7. Click **Save Survey** to persist everything

The survey auto‑saves questions as you add/edit/delete them via AJAX.

## Publishing

In the builder, toggle the **Published** switch. Published surveys appear on the respond page; unpublished ones do not.

## Responding (`/surveys/{id}/respond`)

Open the public response form, fill in every field, and click **Submit**. Required fields are marked and validated. After submission, a success message confirms the response was recorded.

## Viewing Responses (`/surveys/{id}/responses`)

A table displays every submission with the respondent's answers. Each column is a survey question; each row is one response. The submission timestamp is shown in the first column.

## Theme Toggle

Click the **sun/moon icon** in the header to switch between light and dark themes. Your preference is saved in `localStorage` and persists across page loads.
