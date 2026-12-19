# Zero-cost deployment
Use three Cloudflare Pages projects connected to this repository. Root directory: repository root. Production branch: main. Set NODE_VERSION=22.
| Project | Build command | Output directory |
|---|---|---|
| Public | npm run build -w @nexovate/website | apps/website/out |
| Customer | npm run build -w @nexovate/customer-portal | apps/customer-portal/out |
| Admin | npm run build -w @nexovate/admin | apps/admin/out |
Set NEXT_PUBLIC_SUPABASE_URL and NEXT_PUBLIC_SUPABASE_ANON_KEY in both portal builds. Set NEXT_PUBLIC_CUSTOMER_PORTAL_URL in the public build after creating the customer Pages project. Configure allowed auth redirect URLs in Supabase. Apply SQL migrations in order and assign the owner using the trusted SQL editor, never through public registration. Do not deploy with a service-role key. Static assets are public; database RLS is the authorization boundary. Verify MFA, data isolation and payment recording before live use. Enable Cloudflare Web Analytics for public pages from the dashboard if desired. No Workers backend is necessary for current Supabase-backed workflows; add one only for server-only integrations. NEXOPAY is manual external payment reconciliation, not an automated checkout. No merchant UPI ID is configured. Free-tier usage limits and subdomain availability apply. No Cloudflare or Supabase account has been connected.
