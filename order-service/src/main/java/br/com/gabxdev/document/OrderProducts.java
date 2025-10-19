package br.com.gabxdev.document;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class OrderProducts {

    private Product product;

    private int quantity;
}
