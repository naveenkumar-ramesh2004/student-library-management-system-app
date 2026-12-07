package com.naveen.student_library_management_system_app.service;


import com.naveen.student_library_management_system_app.RequestDto.CardRequestDto;
import com.naveen.student_library_management_system_app.ResponseDto.CardResponseDto;
import com.naveen.student_library_management_system_app.model.Card;
import com.naveen.student_library_management_system_app.repository.CardRepository;
import org.springframework.stereotype.Service;

@Service
public class CardService {

    CardRepository cardRepository;


    CardService(CardRepository cardRepository){
        this.cardRepository=cardRepository;
    }

    public Card findById(Integer id) {
        return cardRepository.findById(id).orElse(null);
    }

    public CardResponseDto getById(Integer id){
        Card card=cardRepository.findById(id).orElse(null);
        if(card!=null) {
            return CardResponseDto.builder()
                    .id(card.getId())
                    .issueDate(card.getIssueDate())
                    .expiryDate(card.getExpiryDate())
                    .hasActiveBook(card.getHasActiveBook())
                    .penalty(card.getPenalty())
                    .build();
        }
        return null;
    }

    public String rePayCardPenaltyAmount(Integer id, CardRequestDto cardRequestDto){
        Card card=cardRepository.findById(id).orElse(null);
        if(card!=null){
            if(card.getPenalty().equals(cardRequestDto.getPayPenalty())){
                card.setPenalty(0);
                this.save(card);
                return "You successfully paid the penalty amount= "+cardRequestDto.getPayPenalty();
            }
            return "Please pay the accurate penalty amount. "+card.getPenalty();

        }
        return "Invalid card ID. ";
    }


    public void save(Card card){
        cardRepository.save(card);
    }

    public Card deleteCard(Integer id){
        Card card = cardRepository.findById(id).orElse(null);
        if(card!=null) {
            cardRepository.deleteById(id);
            return card;
        }
        return null;
    }

}
