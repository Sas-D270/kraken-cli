# NA JUST 1K — Vite website

**Pay. Enter. Collect Nothing.**

A mobile-first Nigerian digital entertainment experience built with Vite, React and TypeScript.

## Current build

- Premium black-and-gold responsive landing page.
- English, Yorùbá, Hausa and Igbo language selection.
- How-it-works, transparency, empty-room preview and FAQ sections.
- One-time ₦1,000 concept clearly disclosed.
- OPay transfer details displayed as a preview only.
- Payment action deliberately disabled until the receiving account name, refund/access terms, backend verification and daily-cap enforcement are configured.
- No card payments, subscriptions or automatic renewals.

## Run locally

```bash
npm install
npm run dev
```

Create a production build:

```bash
npm run build
npm run preview
```

## Important: preview, not live payments

This Vite project is currently a **frontend preview**. It does not accept or verify money, create customer accounts, issue receipts, store payment references, grant paid access, or enforce the ₦50,000 daily collection cap. Those controls must be implemented server-side before launch.

Never approve a transfer from a screenshot alone. A production payment workflow needs a protected backend, database transaction locking for the daily cap, unique transaction-reference constraints, admin authentication, audit logging, and manual confirmation against the actual receiving-account statement.

The account name is intentionally marked for confirmation. Confirm the beneficiary name inside OPay before enabling transfers. Publish the access duration and refund policy before accepting payment.

## Planned production architecture

- Frontend: Vite + React + TypeScript.
- API: Node.js service with authenticated admin routes.
- Database: PostgreSQL.
- Timezone for the collection cap: Africa/Lagos.
- Payment: one-time bank transfer to the confirmed OPay beneficiary.
- Daily successful collection ceiling: ₦50,000, enforced atomically by the backend.
- Contact form: Web3Forms after its access key is supplied. No key is embedded in this repository.

## Deploy

The production build is generated in `dist/`. It can be hosted on a static host such as GitHub Pages, Netlify or Cloudflare Pages after the repository's deployment settings are configured. A separate backend host and database are required for live accounts and payment verification.