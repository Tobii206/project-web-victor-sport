IF COL_LENGTH('hoa_don','tong_tien_da_hoan') IS NULL
    ALTER TABLE hoa_don ADD tong_tien_da_hoan DECIMAL(18,2) NOT NULL CONSTRAINT DF_hd_da_hoan DEFAULT 0;
GO
IF COL_LENGTH('hoa_don_chi_tiet','so_luong_da_tra') IS NULL
    ALTER TABLE hoa_don_chi_tiet ADD so_luong_da_tra INT NOT NULL CONSTRAINT DF_hdct_da_tra DEFAULT 0;
GO
IF COL_LENGTH('van_don_ghn','da_nhan_hang_hoan') IS NULL
    ALTER TABLE van_don_ghn ADD da_nhan_hang_hoan BIT NOT NULL CONSTRAINT DF_van_don_ghn_da_nhan_hoan DEFAULT 0;
GO
IF COL_LENGTH('van_don_ghn','ngay_nhan_hang_hoan') IS NULL
    ALTER TABLE van_don_ghn ADD ngay_nhan_hang_hoan DATETIME2 NULL;
GO
IF COL_LENGTH('van_don_ghn','nguoi_nhan_hang_hoan') IS NULL
    ALTER TABLE van_don_ghn ADD nguoi_nhan_hang_hoan INT NULL;
GO
IF OBJECT_ID('yeu_cau_tra_hang','U') IS NULL
BEGIN
    CREATE TABLE yeu_cau_tra_hang (
        id INT IDENTITY PRIMARY KEY,
        ma_yeu_cau AS 'TH'+RIGHT('000000'+CAST(id AS VARCHAR(10)),6) PERSISTED,
        ma_tao VARCHAR(36) NOT NULL UNIQUE,
        id_hoa_don INT NOT NULL REFERENCES hoa_don(id),
        trang_thai VARCHAR(30) NOT NULL DEFAULT 'CHO_XAC_NHAN',
        ly_do NVARCHAR(100) NOT NULL,ghi_chu NVARCHAR(1000),
        hinh_thuc_tra VARCHAR(20) NOT NULL,
        phuong_thuc_hoan VARCHAR(10) NOT NULL,
        ngan_hang NVARCHAR(100),so_tai_khoan VARCHAR(34),chu_tai_khoan NVARCHAR(100),
        hang_van_chuyen NVARCHAR(100),ma_van_don VARCHAR(100),
        phi_gui_tra_ghn DECIMAL(18,0) NOT NULL CONSTRAINT DF_yeu_cau_tra_hang_phi_ghn DEFAULT 0,
        so_tien_hoan DECIMAL(18,2) NOT NULL CHECK(so_tien_hoan>=0),
        ngay_tao DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        ngay_cap_nhat DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        ngay_hoan_tien DATETIME2,
        nguoi_tao_khach INT REFERENCES khach_hang(id),nguoi_tao_nv INT REFERENCES nhan_vien(id),
        CONSTRAINT CK_th_trang_thai CHECK(trang_thai IN ('CHO_XAC_NHAN','DA_XAC_NHAN','DANG_GUI_HANG','DA_NHAN_HANG','DANG_KIEM_TRA','DA_DUYET_HOAN_TRA','DA_HOAN_TIEN','TU_CHOI','DA_HUY')),
        CONSTRAINT CK_th_hinh_thuc CHECK(hinh_thuc_tra IN ('GUI_HANG','TAI_CUA_HANG')),
        CONSTRAINT CK_th_hoan CHECK(phuong_thuc_hoan IN ('CASH','BANK'))
    );
    CREATE INDEX IX_th_hoa_don ON yeu_cau_tra_hang(id_hoa_don,id);
    CREATE INDEX IX_th_trang_thai ON yeu_cau_tra_hang(trang_thai,ngay_tao);
END;
GO
IF COL_LENGTH('yeu_cau_tra_hang','phi_gui_tra_ghn') IS NULL
    ALTER TABLE yeu_cau_tra_hang ADD phi_gui_tra_ghn DECIMAL(18,0) NOT NULL
        CONSTRAINT DF_yeu_cau_tra_hang_phi_ghn_migration DEFAULT 0;
GO
IF OBJECT_ID('chi_tiet_tra_hang','U') IS NULL
BEGIN
    CREATE TABLE chi_tiet_tra_hang (
        id INT IDENTITY PRIMARY KEY,id_yeu_cau INT NOT NULL REFERENCES yeu_cau_tra_hang(id),
        id_hoa_don_chi_tiet INT NOT NULL REFERENCES hoa_don_chi_tiet(id),
        so_luong INT NOT NULL CHECK(so_luong>0),
        so_tien_hoan DECIMAL(18,2) NOT NULL CHECK(so_tien_hoan>=0),
        so_luong_nhap INT NOT NULL DEFAULT 0,so_luong_loi INT NOT NULL DEFAULT 0,
        CONSTRAINT UQ_ctth_dong UNIQUE(id_yeu_cau,id_hoa_don_chi_tiet),
        CONSTRAINT CK_ctth_kiem_tra CHECK(so_luong_nhap>=0 AND so_luong_loi>=0 AND so_luong_nhap+so_luong_loi<=so_luong)
    );
END;
GO
IF OBJECT_ID('anh_minh_chung_tra_hang','U') IS NULL
BEGIN
    CREATE TABLE anh_minh_chung_tra_hang (
        id INT IDENTITY PRIMARY KEY,id_yeu_cau INT NOT NULL REFERENCES yeu_cau_tra_hang(id),
        du_lieu VARBINARY(MAX) NOT NULL CHECK(DATALENGTH(du_lieu)<=5242880)
    );
END;
GO
IF OBJECT_ID('lich_su_tra_hang','U') IS NULL
BEGIN
    CREATE TABLE lich_su_tra_hang (
        id INT IDENTITY PRIMARY KEY,id_yeu_cau INT NOT NULL REFERENCES yeu_cau_tra_hang(id),
        trang_thai VARCHAR(30) NOT NULL,noi_dung NVARCHAR(1000) NOT NULL,
        id_khach INT REFERENCES khach_hang(id),id_nhan_vien INT REFERENCES nhan_vien(id),
        ngay_tao DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;
GO
IF OBJECT_ID('giao_dich_hoan_tien','U') IS NULL
BEGIN
    CREATE TABLE giao_dich_hoan_tien (
        id INT IDENTITY PRIMARY KEY,id_yeu_cau INT NOT NULL UNIQUE REFERENCES yeu_cau_tra_hang(id),
        id_hoa_don INT NOT NULL REFERENCES hoa_don(id),so_tien DECIMAL(18,2) NOT NULL CHECK(so_tien>=0),
        phuong_thuc VARCHAR(10) NOT NULL,ma_giao_dich NVARCHAR(100) NOT NULL UNIQUE,
        id_nhan_vien INT NOT NULL REFERENCES nhan_vien(id),ngay_tao DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;
GO
IF OBJECT_ID('san_pham_hoan_tra','U') IS NULL
BEGIN
    CREATE TABLE san_pham_hoan_tra (
        id INT IDENTITY PRIMARY KEY,id_chi_tiet_tra INT NOT NULL UNIQUE REFERENCES chi_tiet_tra_hang(id),
        id_chi_tiet_san_pham INT NOT NULL REFERENCES chi_tiet_san_pham(id),
        so_luong INT NOT NULL CHECK(so_luong>0),ghi_chu NVARCHAR(1000),
        ngay_tao DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;
GO
IF COL_LENGTH('san_pham_hoan_tra','so_luong_da_sua') IS NULL
    ALTER TABLE san_pham_hoan_tra ADD so_luong_da_sua INT NOT NULL
        CONSTRAINT DF_san_pham_hoan_tra_da_sua DEFAULT 0;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_san_pham_hoan_tra_da_sua')
    ALTER TABLE san_pham_hoan_tra ADD CONSTRAINT CK_san_pham_hoan_tra_da_sua
        CHECK (so_luong_da_sua >= 0 AND so_luong_da_sua <= so_luong);
GO

IF COL_LENGTH('giao_dich_hoan_tien','phi_gui_tra') IS NULL
BEGIN
    ALTER TABLE giao_dich_hoan_tien
        ADD phi_gui_tra DECIMAL(18,2) NOT NULL
            CONSTRAINT DF_giao_dich_hoan_tien_phi_gui_tra DEFAULT (0);
END;
GO

IF COL_LENGTH('chi_tiet_tra_hang','duoc_duyet') IS NULL
    ALTER TABLE chi_tiet_tra_hang ADD duoc_duyet BIT NOT NULL CONSTRAINT DF_ctth_duyet DEFAULT 1;
GO
IF OBJECT_ID('yeu_cau_doi_hang','U') IS NULL
BEGIN
    CREATE TABLE yeu_cau_doi_hang (
        id INT IDENTITY PRIMARY KEY,
        ma_yeu_cau AS 'DH'+RIGHT('000000'+CAST(id AS VARCHAR(10)),6) PERSISTED,
        ma_tao VARCHAR(36) NOT NULL UNIQUE,
        id_hoa_don INT NOT NULL REFERENCES hoa_don(id),
        trang_thai VARCHAR(24) NOT NULL DEFAULT 'CHO_XAC_NHAN',
        ly_do NVARCHAR(100) NOT NULL, ghi_chu NVARCHAR(1000),
        hinh_thuc_tra VARCHAR(20) NOT NULL,
        hang_van_chuyen NVARCHAR(100), ma_van_don VARCHAR(100),
        ngay_tao DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        ngay_cap_nhat DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        nguoi_tao_khach INT REFERENCES khach_hang(id), nguoi_tao_nv INT REFERENCES nhan_vien(id),
        CONSTRAINT CK_dh_trang_thai CHECK(trang_thai IN ('CHO_XAC_NHAN','DA_XAC_NHAN','DANG_GUI_HANG','DA_NHAN_HANG','DA_DOI_HANG','TU_CHOI','DA_HUY')),
        CONSTRAINT CK_dh_ly_do CHECK(ly_do IN (N'Sai size',N'Sai màu')),
        CONSTRAINT CK_dh_hinh_thuc CHECK(hinh_thuc_tra IN ('GUI_HANG','TAI_CUA_HANG'))
    );
    CREATE INDEX IX_dh_hoa_don ON yeu_cau_doi_hang(id_hoa_don,id);
    CREATE INDEX IX_dh_trang_thai ON yeu_cau_doi_hang(trang_thai,ngay_tao);
END;
GO
IF COL_LENGTH('yeu_cau_doi_hang','phi_gui_tra_ghn') IS NULL
    ALTER TABLE yeu_cau_doi_hang ADD phi_gui_tra_ghn DECIMAL(18,0) NOT NULL
        CONSTRAINT DF_yeu_cau_doi_hang_phi_ghn DEFAULT 0;
GO
IF OBJECT_ID('chi_tiet_doi_hang','U') IS NULL
BEGIN
    CREATE TABLE chi_tiet_doi_hang (
        id INT IDENTITY PRIMARY KEY,
        id_yeu_cau INT NOT NULL REFERENCES yeu_cau_doi_hang(id),
        id_hoa_don_chi_tiet INT NOT NULL REFERENCES hoa_don_chi_tiet(id),
        id_chi_tiet_san_pham_moi INT NOT NULL REFERENCES chi_tiet_san_pham(id),
        so_luong INT NOT NULL CHECK(so_luong>0),
        CONSTRAINT UQ_ctdh_dong UNIQUE(id_yeu_cau,id_hoa_don_chi_tiet)
    );
END;
GO
IF COL_LENGTH('chi_tiet_doi_hang','da_giu_ton') IS NULL
    ALTER TABLE chi_tiet_doi_hang ADD da_giu_ton BIT NOT NULL CONSTRAINT DF_ctdh_giu_ton DEFAULT 0;
GO
IF OBJECT_ID('lich_su_doi_hang','U') IS NULL
BEGIN
    CREATE TABLE lich_su_doi_hang (
        id INT IDENTITY PRIMARY KEY,
        id_yeu_cau INT NOT NULL REFERENCES yeu_cau_doi_hang(id),
        trang_thai VARCHAR(24) NOT NULL, noi_dung NVARCHAR(1000) NOT NULL,
        id_khach INT REFERENCES khach_hang(id), id_nhan_vien INT REFERENCES nhan_vien(id),
        ngay_tao DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;
GO
IF COL_LENGTH('lich_su_hoa_don','id_yeu_cau_doi_hang') IS NULL
    ALTER TABLE lich_su_hoa_don ADD id_yeu_cau_doi_hang INT NULL REFERENCES yeu_cau_doi_hang(id);
GO
