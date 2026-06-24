// package com.samatontine.xalisso.features.user_management.controller;
// import com.samatontine.xalisso.config.Constants;
// import com.samatontine.xalisso.domain.User;
// import com.samatontine.xalisso.features.user_account.dto.AdminUserDTO;
// import com.samatontine.xalisso.features.user_account.repository.UserRepository;
// import com.samatontine.xalisso.features.user_account.service.UserService;
// import com.samatontine.xalisso.security.AuthoritiesConstants;
// import com.samatontine.xalisso.service.MailService;
// import com.samatontine.xalisso.web.rest.errors.BadRequestAlertException;
// import com.samatontine.xalisso.web.rest.errors.EmailAlreadyUsedException;
// import com.samatontine.xalisso.web.rest.errors.LoginAlreadyUsedException;
// import jakarta.validation.Valid;
// import jakarta.validation.constraints.Pattern;
// import java.net.URI;
// import java.net.URISyntaxException;
// import java.util.*;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.data.domain.Page;
// import org.springframework.data.domain.Pageable;
// import org.springframework.data.domain.Sort;
// import org.springframework.http.HttpHeaders;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.web.bind.annotation.*;
// import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
// import tech.jhipster.web.util.HeaderUtil;
// import tech.jhipster.web.util.PaginationUtil;
// import tech.jhipster.web.util.ResponseUtil;
// /**
//  * REST controller for managing users.
//  * Admin-only operations for user management and account administration.
//  */
// @RestController
// @RequestMapping("/api/admin")
// public class UserManagementController {
//     private static final List<String> ALLOWED_ORDERED_PROPERTIES = Collections.unmodifiableList(
//         Arrays.asList("id", "login", "firstName", "lastName", "email", "activated", "langKey", "createdBy", "createdDate", "lastModifiedBy", "lastModifiedDate")
//     );
//     private static final Logger LOG = LoggerFactory.getLogger(UserManagementController.class);
//     @Value("${jhipster.clientApp.name:xalisso}")
//     private String applicationName;
//     private final UserService userService;
//     private final UserRepository userRepository;
//     private final MailService mailService;
//     public UserManagementController(UserService userService, UserRepository userRepository, MailService mailService) {
//         this.userService = userService;
//         this.userRepository = userRepository;
//         this.mailService = mailService;
//     }
//     /**
//      * POST /admin/users : Create a new user.
//      * Admin operation to create users and send activation email.
//      */
//     @PostMapping("/users")
//     @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
//     public ResponseEntity<User> createUser(@Valid @RequestBody AdminUserDTO userDTO) throws URISyntaxException {
//         LOG.debug("REST request to create User : {}", userDTO);
//         if (userDTO.getId() != null) {
//             throw new BadRequestAlertException("A new user cannot already have an ID", "userManagement", "idexists");
//         } else if (userRepository.findOneByLogin(userDTO.getLogin().toLowerCase()).isPresent()) {
//             throw new LoginAlreadyUsedException();
//         } else if (userRepository.findOneByEmailIgnoreCase(userDTO.getEmail()).isPresent()) {
//             throw new EmailAlreadyUsedException();
//         } else {
//             User newUser = userService.createUser(userDTO);
//             mailService.sendCreationEmail(newUser);
//             return ResponseEntity.created(new URI("/api/admin/users/" + newUser.getLogin()))
//                 .headers(HeaderUtil.createAlert(applicationName, "userManagement.created", newUser.getLogin()))
//                 .body(newUser);
//         }
//     }
//     /**
//      * PUT /admin/users : Update an existing user.
//      * Prevents modification of login as it's synchronized with phone number in UserProfile.
//      */
//     @PutMapping({"/users", "/users/{login}"})
//     @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
//     public ResponseEntity<AdminUserDTO> updateUser(
//         @PathVariable(name = "login", required = false) @Pattern(regexp = Constants.LOGIN_REGEX) String login,
//         @Valid @RequestBody AdminUserDTO userDTO
//     ) {
//         LOG.debug("REST request to update User : {}", userDTO);
//         Optional<User> existingUser = userRepository.findOneByEmailIgnoreCase(userDTO.getEmail());
//         if (existingUser.isPresent() && (!existingUser.orElseThrow().getId().equals(userDTO.getId()))) {
//             throw new EmailAlreadyUsedException();
//         }
//         existingUser = userRepository.findOneByLogin(userDTO.getLogin().toLowerCase());
//         if (existingUser.isPresent() && (!existingUser.orElseThrow().getId().equals(userDTO.getId()))) {
//             throw new LoginAlreadyUsedException();
//         }
//         // Prevent changing login directly; login must be synchronized with UserProfile.phoneNumber
//         Optional<User> userById = userRepository.findById(userDTO.getId());
//         if (userById.isPresent()) {
//             String currentLogin = userById.get().getLogin();
//             if (!currentLogin.equals(userDTO.getLogin().toLowerCase())) {
//                 throw new BadRequestAlertException(
//                     "Changing login is not allowed; login is synchronized with phoneNumber",
//                     "userManagement",
//                     "loginimmutable"
//                 );
//             }
//         }
//         Optional<AdminUserDTO> updatedUser = userService.updateUser(userDTO);
//         return ResponseUtil.wrapOrNotFound(
//             updatedUser,
//             HeaderUtil.createAlert(applicationName, "userManagement.updated", userDTO.getLogin())
//         );
//     }
//     /**
//      * GET /admin/users : Get all users (paginated).
//      */
//     @GetMapping("/users")
//     @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
//     public ResponseEntity<List<AdminUserDTO>> getAllUsers(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
//         LOG.debug("REST request to get all users for admin");
//         if (!onlyContainsAllowedProperties(pageable)) {
//             return ResponseEntity.badRequest().build();
//         }
//         final Page<AdminUserDTO> page = userService.getAllManagedUsers(pageable);
//         HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
//         return new ResponseEntity<>(page.getContent(), headers, HttpStatus.OK);
//     }
//     private boolean onlyContainsAllowedProperties(Pageable pageable) {
//         return pageable.getSort().stream().map(Sort.Order::getProperty).allMatch(ALLOWED_ORDERED_PROPERTIES::contains);
//     }
//     /**
//      * GET /admin/users/:login : Get one user by login.
//      */
//     @GetMapping("/users/{login}")
//     @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
//     public ResponseEntity<AdminUserDTO> getUser(@PathVariable("login") @Pattern(regexp = Constants.LOGIN_REGEX) String login) {
//         LOG.debug("REST request to get User : {}", login);
//         return ResponseUtil.wrapOrNotFound(userService.getUserWithAuthoritiesByLogin(login).map(AdminUserDTO::new));
//     }
//     /**
//      * DELETE /admin/users/:login : Delete a user.
//      */
//     @DeleteMapping("/users/{login}")
//     @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
//     public ResponseEntity<Void> deleteUser(@PathVariable("login") @Pattern(regexp = Constants.LOGIN_REGEX) String login) {
//         LOG.debug("REST request to delete User: {}", login);
//         userService.deleteUser(login);
//         return ResponseEntity.noContent()
//             .headers(HeaderUtil.createAlert(applicationName, "userManagement.deleted", login))
//             .build();
//     }
// }
