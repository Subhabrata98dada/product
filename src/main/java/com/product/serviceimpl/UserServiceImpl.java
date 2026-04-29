package com.product.serviceimpl;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.product.dto.AddUserDto;
import com.product.dto.EmailOtpVerifyDto;
import com.product.entity.User;
import com.product.events.SimpleMessageEvent;
import com.product.mapping.ModelMapper;
import com.product.repository.UserRepository;
import com.product.service.UserService;
import com.product.util.EmailMessageBuilderUtil;

@Service
public class UserServiceImpl implements UserService{

	@Autowired
	private EmailMessageBuilderUtil emailMessageBuilder;
	
	@Autowired
	private Random random;
	
	@Autowired
	@Qualifier("otpholder")
	private Map<String,Object[]> otpHolder;
	
	@Autowired
	private ApplicationEventPublisher eventPublisher;
	
	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private UserRepository userRepo;
	
	@Override
	public String initiateUserVarificationService(AddUserDto dto) {
		
//		System.out.println(Thread.currentThread());
		Integer otp=random.nextInt(100000,999999);
		String otpMessage=emailMessageBuilder.otpMessageBuilder(dto.getName(), otp);
//		mailService.sentEmail(dto.getEmail(), otpMessage);
		SimpleMessageEvent emailEvent=SimpleMessageEvent.builder()
				.recieverEmail(dto.getEmail())
				.message(otpMessage)
				.subject("Products alert : OTP").build();
		eventPublisher.publishEvent(emailEvent);
		Object[] tempOtpData= {otp+"",LocalDateTime.now().plusMinutes(2),dto};
		otpHolder.put(dto.getEmail(), tempOtpData);
		return "Otp sent to email "+dto.getEmail();
	}

	@Override
	public String finalUserVerificationService(EmailOtpVerifyDto dto) {
		Object[] tempUserData=otpHolder.get(dto.getEmail());
		if(tempUserData==null) {
			throw new RuntimeException("Invalid email id");
		}
		LocalDateTime currDateTime=LocalDateTime.now();
		LocalDateTime expiryDateTime=(LocalDateTime)tempUserData[1];
		if(currDateTime.isAfter(expiryDateTime)) {
			throw new RuntimeException("Time over , use keypad");
		}
		String userOtp=dto.getOtp();
		String inMemoryOtp=(String)tempUserData[0];
		if(!inMemoryOtp.equals(userOtp)) {
			throw new RuntimeException("Invalid OTP");
		}
		//TODO get user object from dto , save the object in db
		AddUserDto userDto=(AddUserDto)tempUserData[2];
		User user=modelMapper.addUserDtoToUserEntity(userDto);
		userRepo.save(user);
		String message=emailMessageBuilder.userRegisterMessageBuilder(userDto.getName());
		SimpleMessageEvent event=SimpleMessageEvent.builder()
				.recieverEmail(dto.getEmail())
				.message(message)
				.subject("ALERT:User registration").build();
		eventPublisher.publishEvent(event);
		return "User saved";
	}

}
