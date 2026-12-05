CREATE TABLE members (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254),
    phone VARCHAR(30),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_members_email (email),
    INDEX idx_members_name (full_name)
) ENGINE=InnoDB;

CREATE TABLE loans (
    id BIGINT NOT NULL AUTO_INCREMENT,
    book_id INT NOT NULL,
    member_id BIGINT NOT NULL,
    issued_at DATE NOT NULL,
    due_date DATE NOT NULL,
    returned_at DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_loans_book FOREIGN KEY (book_id) REFERENCES books (id),
    CONSTRAINT fk_loans_member FOREIGN KEY (member_id) REFERENCES members (id),
    INDEX idx_loans_member_active (member_id, returned_at),
    INDEX idx_loans_due_active (due_date, returned_at),
    INDEX idx_loans_book_active (book_id, returned_at)
) ENGINE=InnoDB;

INSERT INTO members (full_name)
SELECT DISTINCT b.borrower_name
FROM books b
WHERE b.status = 'Issued'
  AND b.borrower_name IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM members m WHERE m.full_name = b.borrower_name
  );

INSERT INTO loans (book_id, member_id, issued_at, due_date)
SELECT b.id, m.id, COALESCE(b.issue_date, CURRENT_DATE),
       COALESCE(b.due_date, DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY))
FROM books b
JOIN members m ON m.full_name = b.borrower_name
WHERE b.status = 'Issued'
  AND b.borrower_name IS NOT NULL;
