package com.example.data.model

object PostgresSchemaReference {
    val schemaOverview = """
-- JESA GYM AI — PostgreSQL Multi-Tenant Schema & Backend RBAC
-- Authorized Initial Super Admin Email: kodiyatarjesa55@gmail.com
-- Strict Row-Level Security (RLS) isolates every gym tenant.
-- Client-supplied role values are NEVER trusted.

CREATE TABLE gyms (
  gym_id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  tenant_code         VARCHAR(32) UNIQUE NOT NULL,
  gym_name            VARCHAR(120) NOT NULL,
  owner_name          VARCHAR(100) NOT NULL,
  contact_phone       VARCHAR(20) NOT NULL,
  contact_email       VARCHAR(120) NOT NULL,
  whatsapp_number     VARCHAR(20),
  city                VARCHAR(64) NOT NULL,
  state               VARCHAR(64) NOT NULL,
  brand_primary_hex   CHAR(7) NOT NULL DEFAULT '#176BFF',
  brand_secondary_hex CHAR(7) NOT NULL DEFAULT '#0D44B5',
  app_package_id      VARCHAR(160) UNIQUE NOT NULL,
  is_active           BOOLEAN NOT NULL DEFAULT TRUE,
  created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE users (
  user_id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  gym_id         UUID REFERENCES gyms(gym_id), -- NULL only for verified platform super_admin
  role           VARCHAR(24) NOT NULL CHECK (role IN ('super_admin','gym_owner','gym_member')),
  email          VARCHAR(120) UNIQUE NOT NULL,
  email_verified BOOLEAN NOT NULL DEFAULT FALSE,
  auth_sub       TEXT UNIQUE NOT NULL, -- Verified OIDC / Google identity subject
  is_active      BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT super_admin_no_tenant CHECK (role <> 'super_admin' OR gym_id IS NULL)
);

-- Server-only allowlist of authorized platform Super Admins.
-- Direct SELECT/INSERT/UPDATE/DELETE revoked from normal app DB roles.
CREATE TABLE platform_super_admins (
  user_id       UUID PRIMARY KEY REFERENCES users(user_id),
  email         VARCHAR(120) UNIQUE NOT NULL
                  CHECK (lower(email) = 'kodiyatarjesa55@gmail.com'),
  auth_sub      TEXT UNIQUE NOT NULL,
  mfa_required  BOOLEAN NOT NULL DEFAULT TRUE,
  is_active     BOOLEAN NOT NULL DEFAULT TRUE,
  granted_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

REVOKE ALL ON TABLE platform_super_admins FROM PUBLIC;

-- Prevent any non-bootstrap session from assigning super_admin to itself or others.
CREATE OR REPLACE FUNCTION prevent_self_super_admin_escalation()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
  IF NEW.role = 'super_admin' THEN
    IF current_setting('app.bootstrap_authorized', true) IS DISTINCT FROM 'true' THEN
      RAISE EXCEPTION 'Forbidden: super_admin role cannot be assigned by client or standard API.';
    END IF;
    IF NEW.email_verified IS NOT TRUE OR lower(NEW.email) <> 'kodiyatarjesa55@gmail.com' THEN
      RAISE EXCEPTION 'Forbidden: only the verified authorized owner email may hold super_admin.';
    END IF;
  END IF;
  RETURN NEW;
END;
$$;

CREATE TRIGGER trg_block_super_admin_self_assign
  BEFORE INSERT OR UPDATE OF role, email, email_verified ON users
  FOR EACH ROW EXECUTE FUNCTION prevent_self_super_admin_escalation();

-- Server-side authorization function (reads verified JWT claim, never client body)
CREATE OR REPLACE FUNCTION app_is_verified_super_admin() RETURNS BOOLEAN
LANGUAGE sql STABLE SECURITY DEFINER SET search_path = public AS $$
  SELECT EXISTS (
    SELECT 1
    FROM platform_super_admins psa
    JOIN users u ON u.user_id = psa.user_id
    WHERE psa.is_active = TRUE
      AND u.is_active = TRUE
      AND u.email_verified = TRUE
      AND u.role = 'super_admin'
      AND psa.auth_sub = NULLIF(current_setting('app.verified_auth_sub', true), '')
      AND lower(psa.email) = 'kodiyatarjesa55@gmail.com'
      AND lower(psa.email) = lower(NULLIF(current_setting('app.verified_email', true), ''))
  );
$$;

CREATE TABLE membership_plans (
  plan_id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  gym_id        UUID NOT NULL REFERENCES gyms(gym_id),
  name          VARCHAR(80) NOT NULL,
  duration_days INT NOT NULL CHECK (duration_days > 0),
  price_inr     NUMERIC(10,2) NOT NULL CHECK (price_inr >= 0)
);

CREATE TABLE members (
  member_id     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  gym_id        UUID NOT NULL REFERENCES gyms(gym_id),
  member_code   VARCHAR(32) NOT NULL,
  full_name     VARCHAR(120) NOT NULL,
  phone         VARCHAR(20) NOT NULL,
  plan_id       UUID REFERENCES membership_plans(plan_id),
  expiry_date   DATE NOT NULL,
  status        VARCHAR(24) NOT NULL,
  UNIQUE (gym_id, member_code)
);

CREATE TABLE attendance_logs (
  attendance_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  gym_id        UUID NOT NULL REFERENCES gyms(gym_id),
  member_id     UUID NOT NULL REFERENCES members(member_id),
  check_in_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
  method        VARCHAR(24) NOT NULL,
  qr_token_hash TEXT NOT NULL
);

CREATE TABLE payments (
  payment_id     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  gym_id         UUID NOT NULL REFERENCES gyms(gym_id),
  member_id      UUID NOT NULL REFERENCES members(member_id),
  amount_inr     NUMERIC(10,2) NOT NULL,
  method         VARCHAR(24) NOT NULL,
  status         VARCHAR(24) NOT NULL,
  receipt_number VARCHAR(40) UNIQUE NOT NULL,
  paid_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE expenses (
  expense_id    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  gym_id        UUID NOT NULL REFERENCES gyms(gym_id),
  title         VARCHAR(140) NOT NULL,
  category      VARCHAR(36) NOT NULL,
  amount_inr    NUMERIC(10,2) NOT NULL,
  expense_date  DATE NOT NULL
);

CREATE TABLE whatsapp_outbox (
  outbox_id      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  gym_id         UUID NOT NULL REFERENCES gyms(gym_id),
  member_id      UUID REFERENCES members(member_id),
  template_key   VARCHAR(80) NOT NULL,
  language_code  CHAR(2) NOT NULL,
  status         VARCHAR(32) NOT NULL DEFAULT 'STAGED_NOT_SENT',
  created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Strict PostgreSQL Row-Level Security on ALL tenant tables:
ALTER TABLE gyms ENABLE ROW LEVEL SECURITY;
CREATE POLICY super_admin_or_own_gym ON gyms
  USING (
    app_is_verified_super_admin()
    OR gym_id = NULLIF(current_setting('app.verified_gym_id', true), '')::uuid
  );

ALTER TABLE users ENABLE ROW LEVEL SECURITY;
CREATE POLICY super_admin_or_self_user ON users
  USING (
    app_is_verified_super_admin()
    OR auth_sub = NULLIF(current_setting('app.verified_auth_sub', true), '')
  );

ALTER TABLE membership_plans ENABLE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_plans ON membership_plans
  USING (
    app_is_verified_super_admin()
    OR gym_id = NULLIF(current_setting('app.verified_gym_id', true), '')::uuid
  );

ALTER TABLE members ENABLE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_members ON members
  USING (
    app_is_verified_super_admin()
    OR gym_id = NULLIF(current_setting('app.verified_gym_id', true), '')::uuid
  );

ALTER TABLE attendance_logs ENABLE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_attendance ON attendance_logs
  USING (
    app_is_verified_super_admin()
    OR gym_id = NULLIF(current_setting('app.verified_gym_id', true), '')::uuid
  );

ALTER TABLE payments ENABLE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_payments ON payments
  USING (
    app_is_verified_super_admin()
    OR gym_id = NULLIF(current_setting('app.verified_gym_id', true), '')::uuid
  );

ALTER TABLE expenses ENABLE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_expenses ON expenses
  USING (
    app_is_verified_super_admin()
    OR gym_id = NULLIF(current_setting('app.verified_gym_id', true), '')::uuid
  );

ALTER TABLE whatsapp_outbox ENABLE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_outbox ON whatsapp_outbox
  USING (
    app_is_verified_super_admin()
    OR gym_id = NULLIF(current_setting('app.verified_gym_id', true), '')::uuid
  );
    """.trimIndent()

    /**
     * One-time server-side bootstrap SQL executed manually by the platform DB owner
     * AFTER the authorized Google/OIDC account completes its first verified sign-in.
     * Replace :'verified_auth_sub' via psql parameter binding (never concatenate untrusted input).
     */
    val initialSuperAdminBootstrapSql = """
BEGIN;
SET LOCAL app.bootstrap_authorized = 'true';

INSERT INTO users (gym_id, role, email, email_verified, auth_sub, is_active)
VALUES (NULL, 'super_admin', 'kodiyatarjesa55@gmail.com', TRUE, :'verified_auth_sub', TRUE)
ON CONFLICT (email) DO UPDATE
SET role = 'super_admin',
    gym_id = NULL,
    email_verified = TRUE,
    auth_sub = EXCLUDED.auth_sub,
    is_active = TRUE;

INSERT INTO platform_super_admins (user_id, email, auth_sub, mfa_required, is_active)
SELECT u.user_id, lower(u.email), u.auth_sub, TRUE, TRUE
FROM users u
WHERE lower(u.email) = 'kodiyatarjesa55@gmail.com'
  AND u.email_verified = TRUE
ON CONFLICT (user_id) DO UPDATE
SET is_active = TRUE,
    mfa_required = TRUE,
    auth_sub = EXCLUDED.auth_sub;

COMMIT;
    """.trimIndent()
}
