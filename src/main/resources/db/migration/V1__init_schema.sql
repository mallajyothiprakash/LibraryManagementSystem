CREATE TABLE IF NOT EXISTS books (
    id INT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    status VARCHAR(255) DEFAULT 'Available',
    borrower_name VARCHAR(255),
    issue_date DATE,
    due_date DATE,
    return_date DATE,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

ALTER TABLE books
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
