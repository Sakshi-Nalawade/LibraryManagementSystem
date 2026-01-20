-- Create tables for library management system
-- Note: In Oracle, we don't need to create the database as it's already created

-- Create books table
CREATE TABLE books (
    book_id VARCHAR2(10) PRIMARY KEY,
    title VARCHAR2(255) NOT NULL,
    author VARCHAR2(255) NOT NULL,
    category VARCHAR2(50) NOT NULL,
    quantity NUMBER NOT NULL,
    available NUMBER NOT NULL
);

-- Create members table
CREATE TABLE members (
    member_id VARCHAR2(10) PRIMARY KEY,
    name VARCHAR2(255) NOT NULL,
    email VARCHAR2(255) NOT NULL,
    phone VARCHAR2(20) NOT NULL
);

-- Create issues table
CREATE TABLE issues (
    issue_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    book_id VARCHAR2(10),
    member_id VARCHAR2(10),
    issue_date DATE NOT NULL,
    return_date DATE NOT NULL,
    actual_return_date DATE,
    status VARCHAR2(20) NOT NULL,
    CONSTRAINT fk_book FOREIGN KEY (book_id) REFERENCES books(book_id),
    CONSTRAINT fk_member FOREIGN KEY (member_id) REFERENCES members(member_id)
);

-- Create sequence for issue_id (if needed)
CREATE SEQUENCE issue_seq
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE; 