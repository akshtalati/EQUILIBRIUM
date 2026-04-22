CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  first_name VARCHAR(100),
  last_name VARCHAR(100),
  tax_rate NUMERIC(5,2) DEFAULT 30.0,
  role VARCHAR(50) NOT NULL DEFAULT 'INVESTOR',
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE portfolios (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id),
  name VARCHAR(255) NOT NULL,
  description TEXT,
  benchmark VARCHAR(10) DEFAULT 'SPY',
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
  UNIQUE(user_id, name)
);

CREATE TABLE target_allocations (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  portfolio_id UUID NOT NULL REFERENCES portfolios(id) ON DELETE CASCADE,
  asset_class VARCHAR(50) NOT NULL,
  target_percentage NUMERIC(10,6) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  UNIQUE (portfolio_id, asset_class)
);

CREATE TABLE holdings (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  portfolio_id UUID NOT NULL REFERENCES portfolios(id) ON DELETE CASCADE,
  ticker VARCHAR(20) NOT NULL,
  asset_class VARCHAR(50) NOT NULL,
  quantity NUMERIC(18,8) NOT NULL,
  purchase_price NUMERIC(18,2) NOT NULL,
  purchase_date DATE NOT NULL,
  cost_basis NUMERIC(18,2) NOT NULL,
  currency VARCHAR(3) DEFAULT 'USD',
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
  CONSTRAINT chk_quantity_positive CHECK (quantity > 0)
);

CREATE TABLE price_history (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  ticker VARCHAR(20) NOT NULL,
  price_date DATE NOT NULL,
  open_price NUMERIC(18,2),
  close_price NUMERIC(18,2) NOT NULL,
  high_price NUMERIC(18,2),
  low_price NUMERIC(18,2),
  volume BIGINT,
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  UNIQUE (ticker, price_date)
);

CREATE TABLE transactions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  portfolio_id UUID NOT NULL REFERENCES portfolios(id) ON DELETE CASCADE,
  transaction_type VARCHAR(50) NOT NULL,
  ticker VARCHAR(20) NOT NULL,
  quantity NUMERIC(18,8) NOT NULL,
  price NUMERIC(18,2) NOT NULL,
  transaction_date DATE NOT NULL,
  notes TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE tax_lots (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  holding_id UUID NOT NULL REFERENCES holdings(id) ON DELETE CASCADE,
  purchase_date DATE NOT NULL,
  purchase_price NUMERIC(18,2) NOT NULL,
  quantity NUMERIC(18,8) NOT NULL,
  cost_basis NUMERIC(18,2) NOT NULL,
  fifo_order INT NOT NULL,
  is_harvested BOOLEAN DEFAULT FALSE,
  harvested_date DATE,
  created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE tax_transactions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  portfolio_id UUID NOT NULL REFERENCES portfolios(id) ON DELETE CASCADE,
  transaction_type VARCHAR(50) NOT NULL,
  ticker VARCHAR(20) NOT NULL,
  transaction_date DATE NOT NULL,
  quantity NUMERIC(18,8) NOT NULL,
  price NUMERIC(18,2) NOT NULL,
  gain_loss NUMERIC(18,2) NOT NULL,
  tax_year INT NOT NULL,
  wash_sale_match_id UUID REFERENCES tax_transactions(id),
  created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE backtest_runs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  portfolio_id UUID NOT NULL REFERENCES portfolios(id) ON DELETE CASCADE,
  status VARCHAR(30) NOT NULL,
  request_payload JSONB NOT NULL,
  result_payload JSONB,
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_holdings_portfolio ON holdings(portfolio_id);
CREATE INDEX idx_holdings_ticker ON holdings(ticker);
CREATE INDEX idx_price_history_ticker_date ON price_history(ticker, price_date DESC);
CREATE INDEX idx_transactions_portfolio_date ON transactions(portfolio_id, transaction_date DESC);
CREATE INDEX idx_tax_transactions_portfolio_year ON tax_transactions(portfolio_id, tax_year);
