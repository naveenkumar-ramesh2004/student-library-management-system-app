package com.naveen.student_library_management_system_app.controller;


import com.naveen.student_library_management_system_app.RequestDto.CardRequestDto;
import com.naveen.student_library_management_system_app.ResponseDto.CardResponseDto;
import com.naveen.student_library_management_system_app.model.Card;
import com.naveen.student_library_management_system_app.service.CardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/card")
public class CardController {

    CardService cardService;
    CardController(CardService cardService){
        this.cardService=cardService;
    }

    @PatchMapping("rePayCardPenaltyAmount/{id}")
    public String rePayCardPenaltyAmount(@PathVariable Integer id, @RequestBody CardRequestDto cardRequestDto){
        return cardService.rePayCardPenaltyAmount(id,cardRequestDto);
    }

    @GetMapping("getCardById/{id}")
    public CardResponseDto getById(@RequestParam Integer id){
        return cardService.getById(id);
    }

    @DeleteMapping("/deleate/{id}")
    private Card deleate(@PathVariable Integer id){
        return cardService.deleteCard(id);
    }
}
