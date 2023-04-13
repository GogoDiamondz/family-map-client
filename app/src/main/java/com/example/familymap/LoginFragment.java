package com.example.familymap;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import models.Person;
import requests.LoginRequest;
import requests.RegisterRequest;
import results.EventsResult;
import results.LoginResult;
import results.PersonsResult;
import results.RegisterResult;


/**
 * A simple {@link Fragment} subclass.
 * Use the {@link LoginFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class LoginFragment extends Fragment {

    private static final String LOG_TAG = "LoginFragment";
    private static final String SUCCESS = "SuccessKey";
    private static final String MESSAGE = "MessageKey";
    private static final String AUTHTOKEN = "AuthtokenKey";
    private static final String PERSON_ID = "PersonIDKey";
    private Listener listener;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private String authtoken;
    private String personID;
    private EditText serverHost;
    private EditText serverPort;
    private EditText username;
    private EditText password;
    private EditText email;
    private EditText firstName;
    private EditText lastName;
    private RadioGroup gender;
    private String genderText;
    private Button loginButton;
    private Button registerButton;

    public interface Listener {
        void notifyDone();
    }

    public void registerListener(Listener listener) {
        this.listener = listener;
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment LoginFragment.
     */
    public static LoginFragment newInstance() {
        LoginFragment fragment = new LoginFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_login, container, false);

        serverHost = view.findViewById(R.id.serverHostField);
        serverPort = view.findViewById(R.id.serverPortField);
        username = view.findViewById(R.id.usernameField);
        password = view.findViewById(R.id.passwordField);
        email = view.findViewById(R.id.emailField);
        firstName = view.findViewById(R.id.firstNameField);
        lastName = view.findViewById(R.id.lastNameField);

        gender = view.findViewById(R.id.genderField);

        loginButton = view.findViewById(R.id.loginButton);
        registerButton = view.findViewById(R.id.registerButton);

        loginButton.setEnabled(false);
        registerButton.setEnabled(false);

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkLoginFormCompletion();
                checkRegisterFormCompletion();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        serverHost.addTextChangedListener(textWatcher);
        serverPort.addTextChangedListener(textWatcher);
        username.addTextChangedListener(textWatcher);
        password.addTextChangedListener(textWatcher);
        email.addTextChangedListener(textWatcher);
        firstName.addTextChangedListener(textWatcher);
        lastName.addTextChangedListener(textWatcher);

        gender.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId != -1) {
                    checkRegisterFormCompletion();
                }

                switch (checkedId) {
                    case R.id.male_radio_button:
                        genderText = "m";
                        break;
                    case R.id.female_radio_button:
                        genderText = "f";
                        break;
                }
            }
        });

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.println(Log.INFO, LOG_TAG, "Login button clicked");

                Handler loginHandler = new Handler(Looper.getMainLooper()) {
                    @Override
                    public void handleMessage(Message message) {
                        Bundle bundle = message.getData();
                        boolean success = bundle.getBoolean(SUCCESS);
                        String resultsMessage = bundle.getString(MESSAGE);
                        authtoken = bundle.getString(AUTHTOKEN);
                        personID = bundle.getString(PERSON_ID);
                        String host = serverHost.getText().toString();
                        String port = serverPort.getText().toString();
                        ServerProxy server = new ServerProxy(host, port);

                        if (!success) {
                            getActivity().runOnUiThread(() -> Toast.makeText(getActivity(),
                                    resultsMessage,
                                    Toast.LENGTH_LONG).show());
                        }
                        else {
                            // get persons
                            PersonsResult personsResult = server.persons(authtoken);
                            if (!personsResult.isSuccess()) {
                                getActivity().runOnUiThread(() -> Toast.makeText(getActivity(),
                                        personsResult.getMessage(),
                                        Toast.LENGTH_LONG).show());
                            }
                            else {
                                DataCache data = DataCache.getInstance();
                                data.setPersons(personsResult.getData());

                                data.setUserPersonID(personID);
                                Person person = data.getPersonById(personID);
                                String fullName = person.getFirstName() + " " + person.getLastName();

                                getActivity().runOnUiThread(() -> Toast.makeText(
                                        getActivity(),
                                        fullName,
                                        Toast.LENGTH_LONG
                                ).show());

                                if(listener != null) {
                                    listener.notifyDone();
                                }
                            }

                            // get events
                            EventsResult eventsResult = server.events(authtoken);
                            if (!eventsResult.isSuccess()) {
                                getActivity().runOnUiThread(() -> Toast.makeText(getActivity(),
                                        eventsResult.getMessage(),
                                        Toast.LENGTH_LONG).show());
                            }
                            else {
                                DataCache.getInstance().setEvents(eventsResult.getData());
                            }

                        }
                    }
                };

                LoginTask loginTask = new LoginTask(loginHandler,
                        username.getText().toString(), password.getText().toString());

                executor.submit(loginTask);
            }
        });

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Handler registerHandler = new Handler(Looper.getMainLooper()) {
                    @Override
                    public void handleMessage(Message message) {
                        Bundle bundle = message.getData();
                        boolean success = bundle.getBoolean(SUCCESS);
                        String resultsMessage = bundle.getString(MESSAGE);
                        authtoken = bundle.getString(AUTHTOKEN);
                        personID = bundle.getString(PERSON_ID);
                        String host = serverHost.getText().toString();
                        String port = serverPort.getText().toString();
                        ServerProxy server = new ServerProxy(host, port);

                        if (!success) {
                            getActivity().runOnUiThread(() -> Toast.makeText(getActivity(),
                                    resultsMessage,
                                    Toast.LENGTH_LONG).show());
                        }
                        else {
                            // get persons
                            PersonsResult personsResult = server.persons(authtoken);
                            if (!personsResult.isSuccess()) {
                                getActivity().runOnUiThread(() -> Toast.makeText(getActivity(),
                                        personsResult.getMessage(),
                                        Toast.LENGTH_LONG).show());
                            }
                            else {
                                DataCache data = DataCache.getInstance();
                                data.setPersons(personsResult.getData());

                                data.setUserPersonID(personID);
                                Person person = data.getPersonById(personID);
                                String fullName = person.getFirstName() + " " + person.getLastName();

                                getActivity().runOnUiThread(() -> Toast.makeText(
                                        getActivity(),
                                        fullName,
                                        Toast.LENGTH_LONG
                                ).show());

                                if(listener != null) {
                                    listener.notifyDone();
                                }
                            }

                            // get events
                            EventsResult eventsResult = server.events(authtoken);
                            if (!eventsResult.isSuccess()) {
                                getActivity().runOnUiThread(() -> Toast.makeText(getActivity(),
                                        eventsResult.getMessage(),
                                        Toast.LENGTH_LONG).show());
                            }
                            else {
                                DataCache.getInstance().setEvents(eventsResult.getData());
                            }

                        }
                    }
                };

                RegisterTask registerTask = new RegisterTask(registerHandler,
                        username.getText().toString(), password.getText().toString(),
                        email.getText().toString(), firstName.getText().toString(),
                        lastName.getText().toString(), genderText);

                executor.submit(registerTask);
            }
        });

        return view;
    }

    private void checkLoginFormCompletion() {
        loginButton.setEnabled(!TextUtils.isEmpty(serverHost.getText())
                && !TextUtils.isEmpty(serverPort.getText()) && !TextUtils.isEmpty(username.getText())
                && !TextUtils.isEmpty(password.getText()) && TextUtils.isEmpty(email.getText())
                && TextUtils.isEmpty(firstName.getText()) && TextUtils.isEmpty(lastName.getText()));
    }

    private void checkRegisterFormCompletion() {
        registerButton.setEnabled(!TextUtils.isEmpty(serverHost.getText())
                && !TextUtils.isEmpty(serverPort.getText()) && !TextUtils.isEmpty(username.getText())
                && !TextUtils.isEmpty(password.getText()) && !TextUtils.isEmpty(email.getText())
                && !TextUtils.isEmpty(firstName.getText()) && !TextUtils.isEmpty(lastName.getText())
                && gender.getCheckedRadioButtonId() != -1);
    }

    private class LoginTask implements Runnable {
        private final Handler handler;
        private final String username;
        private final String password;

        public LoginTask(Handler handler, String username, String password) {
            this.handler = handler;
            this.username = username;
            this.password = password;
        }

        @Override
        public void run() {
            LoginRequest request = new LoginRequest(username, password);
            String host = serverHost.getText().toString();
            String port = serverPort.getText().toString();
            LoginResult result = new ServerProxy(host, port).login(request);
            sendMessage(result.isSuccess(), result.getMessage(), result.getAuthtoken(), result.getPersonID());
        }

        private void sendMessage(boolean success, String resultMessage, String authtoken, String personID) {
            Message message = Message.obtain();

            Bundle messageBundle = new Bundle();
            messageBundle.putBoolean(SUCCESS, success);
            messageBundle.putString(MESSAGE, resultMessage);
            messageBundle.putString(AUTHTOKEN, authtoken);
            messageBundle.putString(PERSON_ID, personID);

            message.setData(messageBundle);

            handler.handleMessage(message);
        }
    }

    private class RegisterTask implements Runnable {
        private final Handler handler;
        private final String username;
        private final String password;
        private final String email;
        private final String firstName;
        private final String lastName;
        private final String gender;

        public RegisterTask(Handler handler, String username, String password, String email,
                            String firstName, String lastName, String gender) {
            this.handler = handler;
            this.username = username;
            this.password = password;
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.gender = gender;
        }

        @Override
        public void run() {
            RegisterRequest request = new RegisterRequest(username, password, email,
                    firstName, lastName, gender);
            String host = serverHost.getText().toString();
            String port = serverPort.getText().toString();
            RegisterResult result = new ServerProxy(host, port).register(request);
            sendMessage(result.isSuccess(), result.getMessage(), result.getAuthtoken(),
                    result.getPersonID());
        }

        private void sendMessage(boolean success, String resultMessage, String authtoken, String personID) {
            Message message = Message.obtain();

            Bundle messageBundle = new Bundle();
            messageBundle.putBoolean(SUCCESS, success);
            messageBundle.putString(MESSAGE, resultMessage);
            messageBundle.putString(AUTHTOKEN, authtoken);
            messageBundle.putString(PERSON_ID, personID);

            message.setData(messageBundle);

            handler.handleMessage(message);
        }
    }
}
