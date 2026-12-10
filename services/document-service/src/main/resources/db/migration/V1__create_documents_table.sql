CREATE TABLE documents (
                           id UUID PRIMARY KEY,

                           owner_user_id VARCHAR(255) NOT NULL,

                           purchase_id UUID,

                           original_filename VARCHAR(255) NOT NULL,

                           resource_type VARCHAR(30) NOT NULL,

                           mime_type VARCHAR(100) NOT NULL,

                           file_size BIGINT NOT NULL,

                           cloudinary_public_id VARCHAR(500) NOT NULL UNIQUE,

                           cloudinary_resource_type VARCHAR(30) NOT NULL,

                           cloudinary_delivery_type VARCHAR(30) NOT NULL,

                           document_status VARCHAR(30) NOT NULL DEFAULT 'UPLOADED',

                           created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT chk_document_file_size
                               CHECK (file_size > 0),

                           CONSTRAINT chk_document_status
                               CHECK (document_status IN (
                                                          'UPLOADED',
                                                          'PROCESSING',
                                                          'PROCESSED',
                                                          'FAILED'
                                   ))
);

CREATE INDEX idx_documents_owner_user_id
    ON documents(owner_user_id);

CREATE INDEX idx_documents_purchase_id
    ON documents(purchase_id);

CREATE INDEX idx_documents_status
    ON documents(document_status);

CREATE INDEX idx_documents_created_at
    ON documents(created_at);
