# Haven — Spring Boot monitoring dashboard reference implementation

**Haven** is a free, open-source monitoring dashboard written in Spring Boot. Build a customer feedback survey / form builder with drag‑and‑drop field creation, multiple real pages (survey list, builder, response form, responses view), and seeded demo data. Every Haven file — code, design, seeded demo data — ships in this repository under the Apache-2.0 license. Self-host it, or [remix Haven on cenius.ai](https://cenius.ai/marketplace/p/haven-2?ref=gh&utm_campaign=haven-spring-boot) to get a custom build with full rebrand rights.


[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE) ![Stack](https://img.shields.io/badge/Stack-Spring%20Boot-3b82f6) [![Built with cenius.ai](https://img.shields.io/badge/Built%20with-cenius.ai-8b5cf6)](https://cenius.ai)

[![Open in cenius.ai](https://img.shields.io/badge/▶%20Open%20%26%20edit%20in-cenius.ai-8b5cf6?style=for-the-badge)](https://cenius.ai/marketplace/p/haven-2?ref=gh&utm_campaign=haven-spring-boot)

> **▶ [Open & edit in cenius.ai](https://cenius.ai/marketplace/p/haven-2?ref=gh&utm_campaign=haven-spring-boot)** — one click to an editable workspace: describe changes in plain English, get an instant preview, one-click deploy and host. Modifications made on the platform come with full rebrand & relicense rights.

_Local clone? See [Quick start](#quick-start) below. cenius.ai is the zero-setup path._

## Demo

![Haven — monitoring dashboard](.github/media/poster.png)

![Haven demo — monitoring dashboard built with Spring Boot](.github/media/hero_flagship.gif)

📽 **[Watch the walkthrough](https://cenius.ai/marketplace/p/haven-2?ref=gh&utm_campaign=haven-spring-boot)** — plays on cenius.ai · [MP4 file](.github/media/demo.mp4)

## Screenshots

<img src=".github/media/shot-1.png" width="32%" alt="Haven monitoring dashboard screenshot 1"/> <img src=".github/media/shot-2.png" width="32%" alt="Haven monitoring dashboard screenshot 2"/> <img src=".github/media/shot-3.png" width="32%" alt="Haven monitoring dashboard screenshot 3"/>

## Architecture

The repository contains 39 files of Spring Boot source, organised under `data/`, `src/`. The setup script (`install.sh`) installs runtime dependencies and loads a starter dataset so the app is immediately usable. Step-by-step setup guide: [`INSTALL.md`](INSTALL.md).

## Features

- Survey Manager (list, view, delete)
- Drag‑and‑drop Form Builder
- Survey Preview & Publish
- Respondent Survey Form
- Responses List
- Seeded Demo Data
- Light/Dark Theme Toggle
- Responsive Design

## Quick start

```bash
./install.sh   # installs dependencies + seeds demo data
```

See [`INSTALL.md`](INSTALL.md) for full setup and usage instructions.

## Usage guide

### Survey List (`/`)

The home page shows all surveys in a card grid. Each card displays the title, description, publish status, response count, and action buttons:

- **Edit** — open the drag‑and‑drop builder to modify questions
- **Respond** — fill out the survey as a respondent
- **Responses** — view all submitted responses in a table
- **Delete** — remove the survey and all its data

Use the **"New Survey"** button to create a fresh survey.

### Building a Survey (`/surveys/new` or `/surveys/{id}/edit`)

1. Enter a **title** and **description** at the top
2. Click **"Add Question"** to insert a new field
3. Choose the question **type**: Text, Textarea, Select, Checkbox, or Radio
4. Fill in the **label** and (for choice types) comma‑separated **options**
5. Toggle **required** if the field must be completed
6. **Drag** questions by their handle (⋮⋮) to reorder them
7. Click **Save Survey** to persist everything

The survey auto‑saves questions as you add/edit/delete them via AJAX.

### Publishing

In the builder, toggle the **Published** switch. Published surveys appear on the respond page; unpublished ones do not.

### Responding (`/surveys/{id}/respond`)

Open the public response form, fill in every field, and click **Submit**. Required fields are marked and validated. After submission, a success message confirms the response was recorded.

### Viewing Responses (`/surveys/{id}/responses`)

_Full guide: [`USAGE.md`](USAGE.md)_

## FAQ

### What's the quickest way to self-host Haven?

Pull the repo, run `./install.sh`, and you are up — the script installs packages and pre-seeds the database. [`INSTALL.md`](INSTALL.md) covers any platform-specific tweaks.

### How do I customise Haven's branding?

White-labeling is supported: fork the MIT-licensed source and rebrand it yourself, or use [cenius.ai](https://cenius.ai/marketplace/p/haven-2?ref=gh&utm_campaign=haven-spring-boot) to make changes in a guided workspace — platform modifications come with full rebrand rights.

### Can I build a business on Haven?

Confirmed free for commercial use — MIT terms let you incorporate, resell, or ship it in any product. [LICENSE](LICENSE).

### What technologies are in Haven's stack?

The app is built with Spring Boot. What you see in this repo is the full production source, demo data included. Highlights include seeded Demo Data.

### Can I change Haven without writing code?

Open it on [cenius.ai](https://cenius.ai/marketplace/p/haven-2?ref=gh&utm_campaign=haven-spring-boot) and describe the changes you want in plain English — the platform modifies the app and gives you a new, downloadable build.

## License & rebranding

Released under the [Apache License 2.0](LICENSE) (© 2026 Cenius AI) — free for personal and commercial use. The Cenius name/logo are trademarks (see NOTICE).

**Need a customized version?** [Remix this app on cenius.ai](https://cenius.ai/marketplace/p/haven-2?ref=gh&utm_campaign=haven-spring-boot) — modifications made on the platform come with **full rebrand & relicense rights** over your derivative.

## Built with cenius.ai

This entire application — code, design, seeded demo data — was generated on **[cenius.ai](https://cenius.ai)** from a plain-English description.

- 🚀 [Build your own app on cenius.ai](https://cenius.ai)
- 🎛️ [Remix Haven on the marketplace](https://cenius.ai/marketplace/p/haven-2?ref=gh&utm_campaign=haven-spring-boot) — open it in a workspace, prompt for changes, and ship your own version.

More open-source apps: [the Cenius-ai catalog](https://github.com/Cenius-ai) · [showcase index](https://github.com/Cenius-ai/showcase)
