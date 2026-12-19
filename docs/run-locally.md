# Run the three websites locally
Install Node.js 22. Clone the repository, then run npm install at the root. In separate terminals run:
- npm run dev -w @nexovate/website (localhost:3000)
- npm run dev -w @nexovate/customer-portal (localhost:3001)
- npm run dev -w @nexovate/admin (localhost:3002)

No paid services are required for local viewing. For functional accounts and data, configure a Supabase project, apply both SQL migrations, and create the owner as documented in backend-setup.md. Put public Supabase environment values in each portal's .env.local, not in source control. Set NEXT_PUBLIC_CUSTOMER_PORTAL_URL in the public app to the customer portal URL. Run npm run build at the root before deployment. Deploy each Next.js app separately to a commercial-compatible hosting provider; verify current limits and configuration first. No hosting account has been connected and no live deployments have been created.
