# Database Schema untuk Matchan POS dengan Role System

## Updated Database Schema dengan Role System

### 1. Users Table (Updated)
```sql
-- Update existing users table to include role and full_name
ALTER TABLE auth.users 
ADD COLUMN IF NOT EXISTS role text DEFAULT 'cashier',
ADD COLUMN IF NOT EXISTS full_name text,
ADD COLUMN IF NOT EXISTS is_active boolean DEFAULT true;

-- Create custom users table for additional info
CREATE TABLE public.users (
  id uuid primary key references auth.users(id) on delete cascade,
  email text not null,
  full_name text,
  role text not null default 'cashier' check (role in ('cashier', 'manager', 'super_admin')),
  is_active boolean default true,
  created_at timestamp with time zone default now()
);
```

### 2. Categories Table (New - untuk Manager & Super Admin)
```sql
CREATE TABLE public.categories (
  id uuid primary key default gen_random_uuid(),
  name text not null unique,
  description text,
  is_active boolean default true,
  created_at timestamp with time zone default now()
);
```

### 3. Products Table (Updated dengan category)
```sql
-- Update existing products table
ALTER TABLE public.products 
ADD COLUMN IF NOT EXISTS category_id uuid references public.categories(id);

-- Original structure tetap sama:
-- id, name, price, stock, image_url, created_at
```

### 4. Orders Table (Tetap sama)
```sql
-- Struktur tetap sama seperti sebelumnya
-- id, order_number, customer_name, subtotal, cash, change, user_id, created_at
```

### 5. Order Items Table (Tetap sama)
```sql
-- Struktur tetap sama seperti sebelumnya  
-- id, order_id, product_id, qty, price
```

## Role-Based Access Control

### Kasir (Cashier)
- ✅ Akses Transaksi
- ✅ Akses Riwayat Transaksi
- ❌ Manajemen Produk
- ❌ Manajemen Kategori
- ❌ Manajemen User
- ❌ Laporan Penjualan

### Manager
- ✅ Semua fitur Kasir
- ✅ Manajemen Produk (CRUD)
- ✅ Manajemen Kategori (CRUD)
- ❌ Manajemen User
- ❌ Laporan Penjualan

### Super Admin
- ✅ Semua fitur Manager
- ✅ Manajemen User (CRUD)
- ✅ Laporan Penjualan
- ✅ Akses penuh ke semua fitur

## Database Functions untuk Reports

### Sales Report Function (untuk Super Admin)
```sql
CREATE OR REPLACE FUNCTION public.sales_report(
  start_date date,
  end_date date
)
RETURNS json
LANGUAGE plpgsql
AS $$
DECLARE
  result json;
BEGIN
  SELECT json_build_object(
    'total_sales', COALESCE(SUM(o.subtotal), 0),
    'total_transactions', COUNT(o.id),
    'total_products_sold', COALESCE(SUM(oi.qty), 0),
    'average_transaction', COALESCE(AVG(o.subtotal), 0)
  )
  INTO result
  FROM public.orders o
  LEFT JOIN public.order_items oi ON o.id = oi.order_id
  WHERE DATE(o.created_at) BETWEEN start_date AND end_date;
  
  RETURN result;
END;
$$;
```

## Row Level Security (RLS) Policies

### Products Table
```sql
-- Enable RLS
ALTER TABLE public.products ENABLE ROW LEVEL SECURITY;

-- Policy untuk read (semua role bisa baca)
CREATE POLICY "Products read access" ON public.products
  FOR SELECT USING (true);

-- Policy untuk insert/update/delete (hanya manager & super_admin)
CREATE POLICY "Products write access" ON public.products
  FOR ALL USING (
    EXISTS (
      SELECT 1 FROM public.users 
      WHERE id = auth.uid() 
      AND role IN ('manager', 'super_admin')
      AND is_active = true
    )
  );
```

### Categories Table
```sql
-- Enable RLS
ALTER TABLE public.categories ENABLE ROW LEVEL SECURITY;

-- Policy untuk read (semua role bisa baca)
CREATE POLICY "Categories read access" ON public.categories
  FOR SELECT USING (true);

-- Policy untuk write (hanya manager & super_admin)
CREATE POLICY "Categories write access" ON public.categories
  FOR ALL USING (
    EXISTS (
      SELECT 1 FROM public.users 
      WHERE id = auth.uid() 
      AND role IN ('manager', 'super_admin')
      AND is_active = true
    )
  );
```

### Users Table
```sql
-- Enable RLS
ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;

-- Policy untuk read (semua bisa baca profile sendiri, super_admin bisa baca semua)
CREATE POLICY "Users read access" ON public.users
  FOR SELECT USING (
    id = auth.uid() OR
    EXISTS (
      SELECT 1 FROM public.users 
      WHERE id = auth.uid() 
      AND role = 'super_admin'
      AND is_active = true
    )
  );

-- Policy untuk write (hanya super_admin)
CREATE POLICY "Users write access" ON public.users
  FOR ALL USING (
    EXISTS (
      SELECT 1 FROM public.users 
      WHERE id = auth.uid() 
      AND role = 'super_admin'
      AND is_active = true
    )
  );
```

### Orders Table
```sql
-- Enable RLS
ALTER TABLE public.orders ENABLE ROW LEVEL SECURITY;

-- Policy untuk read (user bisa baca order sendiri, super_admin bisa baca semua)
CREATE POLICY "Orders read access" ON public.orders
  FOR SELECT USING (
    user_id = auth.uid() OR
    EXISTS (
      SELECT 1 FROM public.users 
      WHERE id = auth.uid() 
      AND role = 'super_admin'
      AND is_active = true
    )
  );

-- Policy untuk write (semua role aktif bisa create order)
CREATE POLICY "Orders write access" ON public.orders
  FOR INSERT WITH CHECK (
    user_id = auth.uid() AND
    EXISTS (
      SELECT 1 FROM public.users 
      WHERE id = auth.uid() 
      AND is_active = true
    )
  );
```

## Setup Instructions

1. **Jalankan SQL scripts** di atas di Supabase SQL Editor
2. **Setup RLS policies** sesuai dengan role yang diinginkan
3. **Insert default categories** jika diperlukan
4. **Create default super admin user** untuk pertama kali

### Default Categories (Opsional)
```sql
INSERT INTO public.categories (name, description) VALUES
('Minuman', 'Berbagai jenis minuman'),
('Makanan', 'Berbagai jenis makanan'),
('Snack', 'Camilan dan makanan ringan'),
('Dessert', 'Makanan penutup');
```

### Create Default Super Admin
```sql
-- Insert ke auth.users dulu melalui Supabase Auth
-- Kemudian update role:
UPDATE public.users 
SET role = 'super_admin', full_name = 'Super Administrator'
WHERE email = 'admin@matchan.com';
```
