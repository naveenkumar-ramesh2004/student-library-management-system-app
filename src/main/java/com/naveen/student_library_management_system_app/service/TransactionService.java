package com.naveen.student_library_management_system_app.service;


import com.naveen.student_library_management_system_app.RequestDto.TransactionRequestDto;
import com.naveen.student_library_management_system_app.ResponseDto.TransactionResponseDto;
import com.naveen.student_library_management_system_app.enums.TransactionType;
import com.naveen.student_library_management_system_app.model.Book;
import com.naveen.student_library_management_system_app.model.Card;
import com.naveen.student_library_management_system_app.model.Transaction;
import com.naveen.student_library_management_system_app.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.Data;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@Data
public class TransactionService {

    private TransactionRepository transactionRepository;
    private CardService cardService;
    private BookService bookService;

    TransactionService(TransactionRepository transactionRepository,CardService cardService,BookService bookService){
        this.bookService=bookService;
        this.cardService=cardService;
        this.transactionRepository=transactionRepository;

    }

    @Transactional
    public Object addTransaction(TransactionRequestDto transactionRequestDto){

        // Check card is present and hasActiveBook != true
        Card card=cardService.findById(transactionRequestDto.getCardId());
        String failResponse=" Transaction Failed!!!!!!!.";
        String penalityMessage="Zero penalty. ";
        if(card==null){
            return "Invalid card ID."+failResponse;
        }

        if(LocalDate.now().isAfter(card.getExpiryDate())){
            return "Your card is expired. Please renew."+failResponse;
        }


        //Check Book is Present and available copy > 0

        Book book =bookService.findById(transactionRequestDto.getBookId());

        if(book==null){
            return "The book is not available."+failResponse;
        }

        if(TransactionType.BORROW==transactionRequestDto.getTransactionType()){
            if(card.getHasActiveBook()==true){
                return "You must return the previously borrowed book."+failResponse;
            }
            if(card.getPenalty()>0){
                return "before borrowing Book, pay the penalty="+card.getPenalty()+failResponse;
            }
            if(book.getAvailableCopies()<=0){
                return "Right now, the book is not available."+failResponse;
            }
            card.setHasActiveBook(true);
            book.setAvailableCopies(book.getAvailableCopies()-1);
        }
        else if(TransactionType.RETURN==transactionRequestDto.getTransactionType()) {
//            Transaction transaction=transactionRepository.findTopByCardIdOrderByIdDesc(card.getId());
            Transaction transaction=transactionRepository.findLastBorrow(card.getId());
            if(card.getHasActiveBook()==false){
                return "No active borrowed book found on this card to return."+failResponse;
            }
            else if(!transaction.getBook().getId().equals(transactionRequestDto.getBookId())){
                return "Your returning book ID and borrowing book ID are different."+failResponse;
            }
            else if(transaction.getDueDate().isBefore(LocalDate.now())){
                int panlity= (int)ChronoUnit.DAYS.between(transaction.getDueDate(),LocalDate.now())*10;
                 penalityMessage= "For a late-returning book, the penalty is "+panlity ;
                card.setPenalty(panlity);
            }

            card.setHasActiveBook(false);
            book.setAvailableCopies(book.getAvailableCopies() + 1);
        }
        else{
            return "Provide the value transaction type. "+failResponse;
        }

        cardService.save(card);
        bookService.save(book);

        Transaction transaction = new Transaction();
        transaction.setBook(book);
        transaction.setCard(card);
        transaction.setTransactionType(transactionRequestDto.getTransactionType());
        transactionRepository.save(transaction);


        return TransactionResponseDto.builder()
                .bookId(transaction.getBook().getId())
                .cardId(transaction.getCard().getId())
                .transactionType(transaction.getTransactionType())
                .message("Transaction successful.")
                .penalty(penalityMessage)
                .build();

    }



}
