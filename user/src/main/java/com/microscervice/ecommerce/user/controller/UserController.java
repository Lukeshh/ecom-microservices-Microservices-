        package com.microscervice.ecommerce.user.controller;


        import com.microscervice.ecommerce.user.dto.UserDtoRequest;
        import com.microscervice.ecommerce.user.dto.UserDtoResponse;
        import com.microscervice.ecommerce.user.service.UserService;
        import org.slf4j.Logger;
        import org.slf4j.LoggerFactory;
        import org.springframework.http.HttpStatus;
        import org.springframework.http.ResponseEntity;
        import org.springframework.web.bind.annotation.*;

        import java.util.List;

        @RestController
        @RequestMapping("/api/user")
        public class UserController {
            //  private List<UserEntity> userEntityList = new ArrayList<>();
            private Long counter = 1L;
            private final UserService userService;
            private static Logger logger = LoggerFactory.getLogger(UserController.class);
            public UserController(UserService userService) {
                this.userService = userService;
            }


        //    @GetMapping("/api/users")
        //    public List<UserEntity> getUserEntityList() {
        //        return userService.userEntityList();
        //    }

            @PostMapping("/create")
            public UserDtoRequest createUser(@RequestBody UserDtoRequest userDtoRequest) {
                logger.info("Request recieved for creating user"+ userDtoRequest.toString());
                return userService.createUser(userDtoRequest);
            }

            @GetMapping("/{id}")
            public ResponseEntity<UserDtoResponse> getUserById(@PathVariable Long id) {
                logger.info("Request recieved for finding id"+ id.toString());

                return new ResponseEntity<>(userService.findById(id), HttpStatus.OK);

            }

            @GetMapping("/all")
            public ResponseEntity<List<UserDtoResponse>> getAllUserEntity() {
                return new ResponseEntity<>(userService.findAll(), HttpStatus.OK);
            }

            @PutMapping("/update/{id}")
            public ResponseEntity<UserDtoResponse> updateUser(@PathVariable Long id, @RequestBody UserDtoRequest userEntity) {
                boolean updatedUser = userService.updateUser(userEntity, id);

                if (updatedUser) {
                    logger.info("Request recieved for finding id"+ id.toString());
                    return new ResponseEntity<>(HttpStatus.OK);
                } else {
                    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
                }
            }

        }
