package com.backend.urlshortener.util;


import com.backend.urlshortener.model.CounterModel;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static org.springframework.data.mongodb.core.FindAndModifyOptions.options;

@Component
public class Base58 {
    private final String Alphabet="fQm7Xk3SgCwA9yB2J1aN5Z8HjGDEVMPYTW6nK4UeRhsLtxbzFcdprv";
    private final char[] AlphabetArray=Alphabet.toCharArray();
    private final int Base=AlphabetArray.length;



    private static final long MOD = (long) Math.pow(58, 4);
    private static final long SECRET = 1_234_567;


    private final MongoTemplate mongoTemplate;

    public Base58(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    private long getSequence() {

        Query query=new Query(Criteria.where("_id").is("url_sequencer"));
        Update update=new Update().inc("mainCounter",1);


        CounterModel counter=mongoTemplate.findAndModify(
                query,
                update,
                options().returnNew(true).upsert(true),
                CounterModel.class
        );

        if(Objects.isNull(counter)) return 1;

        return counter.getMainCounter();


    }


    public String encode() {
        long counter=getSequence();
        long seq=obfuscate(counter);

        if(seq==0){
            return String.valueOf(AlphabetArray[0]);
        }
        StringBuilder sb=new StringBuilder();

        while(seq>0) {
            int rem=(int) (seq%Base);
            sb.append(AlphabetArray[rem]);
            seq=seq/Base;


        }

        return sb.reverse().toString();


    }


    private long obfuscate(long n) {
        return (n * 1315423911L + SECRET) % MOD;
    }





}
