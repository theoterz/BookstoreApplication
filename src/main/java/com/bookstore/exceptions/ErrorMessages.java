package com.bookstore.exceptions;


public class ErrorMessages {

    private ErrorMessages() {
        throw new IllegalStateException(ErrorMessages.UTIL_CLASS);
    }

    //General Error Messages
    public static final String UTIL_CLASS = "Utility Class";
    public static final String GENERIC_ERROR_MESSAGE = "Something went wrong";
    public static final String REQUIRED_QUANTITY = "Quantity field is required";
    public static final String VALIDATION_ERROR = "Validation failed with errors";
    public static final String POSITIVE_QUANTITY = "Quantity should always be a positive integer";

    //Book Error Messages

    public static final String BOOK_NOT_FOUND = "Book not found";
    public static final String BOOK_ID_REQUIRED = "Book id is required";
    public static final String BOOK_ISBN_REQUIRED = "Book isbn is required";
    public static final String BOOK_ID_NOT_REQUIRED = "Book id is not required";
    public static final String BOOK_AUTHOR_REQUIRED = "Author name is required";
    public static final String BOOK_TITLE_REQUIRED = "The book title is required";
    public static final String BOOK_ISBN_NOT_REQUIRED = "Book isbn is not required";
    public static final String BOOK_ALREADY_IN_CART = "This book is already in the cart";
    public static final String BOOK_ID_POSITIVE = "The book id should be a positive integer";
    public static final String BOOK_POSITIVE_PRICE = "The book price should be a positive double";
    public static final String BOOK_ISBN_PATTERN = "The isbn value should always consist of 13 digits";
    public static final String BOOK_ISBN_REGISTERED = "This isbn is already registered to an other book";

    //Cart Error Messages
    public static final String CART_NOT_FOUND = "Cart not found";
    public static final String CART_ID_REQUIRED = "Cart id is required";
    public static final String CART_ID_NOT_REQUIRED = "Cart id is not required";
    public static final String CART_ID_POSITIVE = "The cart id should be a positive integer";
    public static final String CART_USER_ASSIGNMENT = "Only one cart can be assigned to each user";

    //Cart Item Error Messages
    public static final String CART_ITEM_NOT_FOUND = "Cart item not found";
    public static final String CART_ITEM_ID_REQUIRED = "Cart item id is required";
    public static final String CART_ITEM_ID_NOT_REQUIRED = "Cart item id is not required";
    public static final String CART_ITEM_ID_POSITIVE = "The cart item id should be a positive integer";


    //Order Error Messages
    public static final String ORDER_NOT_FOUND = "Order not found";
    public static final String ORDER_ID_REQUIRED = "Order id is required";
    public static final String ORDER_ID_NOT_REQUIRED = "Order id not required";
    public static final String ORDER_STATUS_REQUIRED = "Order status is required";
    public static final String ORDER_STATUS_NOT_REQUIRED = "Order status is not required";
    public static final String SHIPPING_ADDRESS_REQUIRED = "Shipping address is required";
    public static final String ORDER_BILLING_ADDRESS_REQUIRED = "Billing address is required";
    public static final String ORDER_ID_POSITIVE = "The order id should always be a positive integer";
    public static final String ORDER_EMPTY_CART_ITEM_LIST = "An order cannot be placed when the cart is empty";

    //Genre error messages
    public static final String GENRE_NOT_FOUND = "Genre not found";
    public static final String GENRE_ID_REQUIRED = "Genre id is required";
    public static final String GENRE_NAME_REQUIRED = "Genre is name required";
    public static final String GENRE_ID_NOT_REQUIRED = "Genre id is not required";
    public static final String GENRE_ALREADY_EXISTS = "This genre already exists";
    public static final String GENRE_REFERENCED_BY_BOOKS = "This genre is referenced by books";
    public static final String GENRE_ID_POSITIVE = "The genre id should always be a positive integer";

    //User Error Messages
    public static final String USER_NOT_FOUND = "User not found";
    public static final String USER_ID_REQUIRED = "User id required";
    public static final String USER_EMAIL_REQUIRED = "An email is required";
    public static final String USER_ID_NOT_REQUIRED = "User id is not required";
    public static final String USER_USERNAME_REQUIRED = "Username is required";
    public static final String USER_EMAIL_FORMAT = "Please provide a correct email format";
    public static final String USER_ID_POSITIVE = "The user id should be a positive integer";
    public static final String USER_EMAIL_ASSIGNED = "This email is already assigned to a user";
    public static final String USER_FAVORITE_BOOK_EXISTS = "This book is already listed as favorite by the user";
}
